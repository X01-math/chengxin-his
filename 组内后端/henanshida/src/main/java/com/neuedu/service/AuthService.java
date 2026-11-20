package com.neuedu.service;

import com.mybatisflex.core.query.QueryWrapper;
import com.neuedu.entity.SysMenu;
import com.neuedu.entity.SysRole;
import com.neuedu.entity.SysUser;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录与会话服务：负责手机号和邮箱校验、token 签发、会话过期控制与身份判定。
 *
 * <p>会话存储在进程内的 {@link ConcurrentHashMap} 里，token 为随机 UUID（去横线）。
 * 这意味着：</p>
 * <ul>
 *   <li>重启应用会清空所有登录态，用户需要重新登录；</li>
 *   <li>多实例部署时各实例的会话不共享，需要网关粘性会话或改为 Redis 存储。</li>
 * </ul>
 *
 * <p>身份判定（{@link #userType}）是患者端口禁的根基：角色码为 {@code PATIENT} 且账号绑定了
 * {@code patientId} 才算患者；{@code ADMIN} 为管理员；其余一律视为医护/普通员工。</p>
 */
@Service
public class AuthService {
    private static final long SESSION_MILLIS = 8 * 60 * 60 * 1000L;
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final SysUserService sysUserService;
    private final SysRoleService sysRoleService;
    private final SysMenuService sysMenuService;

    /**
     * 构造器注入。
     *
     * @param sysUserService 用户服务
     * @param sysRoleService 角色服务
     * @param sysMenuService 菜单服务，用于按角色下发菜单权限
     */
    public AuthService(SysUserService sysUserService, SysRoleService sysRoleService,
                       SysMenuService sysMenuService) {
        this.sysUserService = sysUserService;
        this.sysRoleService = sysRoleService;
        this.sysMenuService = sysMenuService;
    }

    /**
     * 账号登录（患者、医护、管理员共用此入口，通过手机号和邮箱组合识别账号）。
     *
     * <p>流程：按手机号和邮箱查启用账号 → 生成 token → 写入会话（8 小时有效）→
     * 返回 token、用户信息、角色码、身份类型、菜单权限。</p>
     *
     * <p>安全细节：返回前把 {@code password} 置空，避免把哈希串带给前端。</p>
     *
     * @param phone 手机号
     * @param email 邮箱
     * @return 登录响应 Map（token/user/roleCode/userType/menus）；账号不存在、联系方式不匹配或已停用时返回 {@code null}
     */
    public Map<String, Object> login(String phone, String email) {
        SysUser user = sysUserService.getOne(QueryWrapper.create()
                .eq("phone", phone == null ? "" : phone.trim())
                .eq("email", email == null ? "" : email.trim())
                .eq("enabled", true));
        if (user == null) {
            return null;
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        user.setPassword(null);
        sessions.put(token, new Session(user, System.currentTimeMillis() + SESSION_MILLIS));
        return response(token, user);
    }

    /**
     * 查询当前登录用户信息（前端刷新页面后用它恢复登录态）。
     *
     * @param token 登录令牌
     * @return 同登录响应结构；token 无效或已过期返回 {@code null}
     */
    public Map<String, Object> current(String token) {
        Session session = getSession(token);
        return session == null ? null : response(token, session.user());
    }

    /**
     * 查询当前用户可访问的菜单（按角色授权）。
     *
     * <p>角色为空或已停用时返回空列表；患者角色在 {@link #response} 中也被强制置空，
     * 因为患者端不使用后台菜单。</p>
     *
     * @param token 登录令牌
     * @return 菜单列表，无权限或未登录时为空列表
     */
    public List<SysMenu> menus(String token) {
        Session session = getSession(token);
        if (session == null) {
            return Collections.emptyList();
        }
        SysUser user = session.user();
        SysRole role = user.getRoleId() == null ? null : sysRoleService.getById(user.getRoleId());
        if (role == null || !Boolean.TRUE.equals(role.getEnabled())) {
            return Collections.emptyList();
        }
        return sysMenuService.listByRole(role.getId());
    }

    /**
     * 退出登录：从会话表中移除 token，随后该 token 立即失效。
     *
     * @param token 登录令牌，可为空（为空时不做任何事）
     */
    public void logout(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }

    /**
     * 取当前 token 对应的用户实体（不含密码）。
     *
     * <p>患者端用它拿 {@code patientId} 作为后续所有查询的过滤条件。</p>
     *
     * @param token 登录令牌
     * @return 用户实体；未登录或已过期返回 {@code null}
     */
    public SysUser currentUser(String token) {
        Session session = getSession(token);
        return session == null ? null : session.user();
    }

    /**
     * 判定当前 token 的身份类型，取值 {@code PATIENT} / {@code ADMIN} / {@code STAFF}。
     *
     * <p>患者端所有接口的第一道门禁就是 {@code "PATIENT".equals(userType(token))}，
     * 因此这里的判定规则（角色码 + 是否绑定患者档案）任何改动都会直接影响患者端可用性。</p>
     *
     * @param token 登录令牌
     * @return 身份类型；未登录返回 {@code null}
     */
    public String userType(String token) {
        SysUser user = currentUser(token);
        if (user == null) {
            return null;
        }
        SysRole role = user.getRoleId() == null ? null : sysRoleService.getById(user.getRoleId());
        return userType(user, role);
    }

    /**
     * 组装统一的登录/当前用户响应结构。
     *
     * <p>菜单权限的特殊处理：患者角色（{@code PATIENT}）一律返回空菜单，
     * 避免患者端拿到后台管理路由；其余角色按授权菜单下发。</p>
     *
     * @param token 登录令牌
     * @param user  用户实体（密码已置空）
     * @return 响应 Map，含 token、user、roleCode、userType、menus
     */
    private Map<String, Object> response(String token, SysUser user) {
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        SysRole role = user.getRoleId() == null ? null : sysRoleService.getById(user.getRoleId());
        String roleCode = role == null ? null : role.getRoleCode();
        result.put("roleCode", roleCode);
        result.put("userType", userType(user, role));
        result.put("menus", role == null || !Boolean.TRUE.equals(role.getEnabled())
                || "PATIENT".equals(roleCode)
                ? Collections.emptyList() : sysMenuService.listByRole(role.getId()));
        return result;
    }

    /**
     * 身份判定核心规则。
     *
     * @param user 用户实体
     * @param role 用户所属角色，可为 {@code null}
     * @return {@code PATIENT}（角色为 PATIENT 且已绑定患者档案）、{@code ADMIN}（角色为 ADMIN）、
     *         其余为 {@code STAFF}
     */
    private String userType(SysUser user, SysRole role) {
        String roleCode = role == null ? "" : role.getRoleCode();
        if ("PATIENT".equals(roleCode) && user.getPatientId() != null) {
            return "PATIENT";
        }
        return "ADMIN".equals(roleCode) ? "ADMIN" : "STAFF";
    }

    /**
     * 取出有效会话，并顺带清理已过期的 token。
     *
     * @param token 登录令牌，可为空
     * @return 有效会话；令牌为空、不存在或已过期返回 {@code null}
     */
    private Session getSession(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        Session session = sessions.get(token);
        if (session == null) {
            return null;
        }
        if (session.expiresAt() < System.currentTimeMillis()) {
            sessions.remove(token);
            return null;
        }
        return session;
    }

    /**
     * 会话记录：登录用户 + 过期时间戳。
     *
     * @param user      登录用户（密码已置空）
     * @param expiresAt 过期时间（毫秒时间戳）
     */
    private record Session(SysUser user, long expiresAt) {
    }
}
