package com.neuedu.config;

import com.neuedu.entity.SysDict;
import com.neuedu.entity.SysMenu;
import com.neuedu.entity.SysRole;
import com.neuedu.entity.SysUser;
import com.neuedu.service.SysDictService;
import com.neuedu.service.SysMenuService;
import com.neuedu.service.SysRoleService;
import com.neuedu.service.SysUserService;
import jakarta.annotation.Resource;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 启动初始化器：应用启动完成后补齐系统运行所需的基础数据。
 *
 * <p>全部逻辑都是"幂等"的——先查存在性再插入，重复启动不会产生重复数据，
 * 因此可以安全地在每次启动时执行，无需手工初始化脚本。</p>
 *
 * <p>初始化内容：</p>
 * <ul>
 *   <li>菜单与管理员账号（13800000000 / admin@medicloud.com）；</li>
 *   <li>基础字典（性别、就诊时段、挂号类型）；</li>
 *   <li>患者角色与演示患者账号（13800000001 / patient@medicloud.com），这是患者端能登录的前提。</li>
 * </ul>
 */
@Component
public class HisDataInitializer implements ApplicationRunner {
    @Resource
    private SysMenuService sysMenuService;
    @Resource
    private SysRoleService sysRoleService;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private SysDictService sysDictService;
    @Resource
    private com.neuedu.service.SysPatientService sysPatientService;
    @Resource
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    /**
     * Spring Boot 启动完成后的回调入口，按顺序执行三类初始化。
     *
     * <p>顺序不能随意调换：角色与菜单必须先于账号创建，否则账号会没有可用角色，
     * 登录后菜单为空。</p>
     *
     * @param args 启动参数（本类未使用）
     */
    @Override
    public void run(ApplicationArguments args) {
        initMenusAndAdmin();
        initDicts();
        initPatient();
    }

    /**
     * 初始化患者角色与演示患者账号（患者端的登录入口数据）。
     *
     * <p>做两件事：</p>
     * <ol>
     *   <li>确保存在 {@code role_code = PATIENT} 的角色——{@code AuthService#userType} 正是靠这个
     *       角色码 + {@code sys_user.patient_id} 才把账号判定为"患者"；</li>
     *   <li>创建一条演示患者档案，并建立一个绑定了该档案的登录账号（手机号 {@code 13800000001}，
     *       邮箱 {@code patient@medicloud.com}），账号通过 {@code patient_id} 关联档案，从而实现
     *       "一个登录账号只对应一份患者档案"。</li>
     * </ol>
     *
     * <p>若演示账号已存在则只补齐缺失的演示联系方式，避免重复建档或覆盖已有资料。</p>
     */
    private void initPatient() {
        SysRole role = sysRoleService.getOne(com.mybatisflex.core.query.QueryWrapper.create()
                .eq("role_code", "PATIENT"));
        if (role == null) {
            role = SysRole.builder().roleName("患者").roleCode("PATIENT")
                    .remark("患者医疗门户").enabled(true).build();
            sysRoleService.save(role);
        }
        SysUser patientUser = sysUserService.getOne(com.mybatisflex.core.query.QueryWrapper.create()
                .eq("employee_no", "patient"));
        if (patientUser != null) {
            ensureDemoContact(patientUser, "13800000001", "patient@medicloud.com");
            return;
        }
        com.neuedu.entity.SysPatient patient = com.neuedu.entity.SysPatient.builder()
                .patientName("演示患者").gender("1").phone("13800000001")
                .idCard("DEMO-PATIENT-001").enabled(true).build();
        sysPatientService.save(patient);
        sysUserService.add(SysUser.builder().realName("演示患者").employeeNo("patient")
                .phone("13800000001").email("patient@medicloud.com")
                .patientId(patient.getId()).roleId(role.getId()).enabled(true).build(), "123456");
    }

    /**
     * 初始化菜单与管理员账号。
     *
     * <p>菜单按"系统管理 / 挂号就诊"两个一级目录分组，每个二级菜单对应前端路由。
     * 若库里已有菜单（非首次启动）则直接复用现有菜单 id 集合，只补建缺失的管理员账号，
     * 避免覆盖用户后续在后台调整过的菜单结构。</p>
     */
    private void initMenusAndAdmin() {
        List<Long> menuIds = new ArrayList<>();
        if (sysMenuService.count() == 0) {
            SysMenu system = saveMenu(null, "系统管理", null, 1);
            menuIds.add(system.getId());
            menuIds.add(saveMenu(system.getId(), "科室管理", "/dept", 1).getId());
            menuIds.add(saveMenu(system.getId(), "医护管理", "/user", 2).getId());
            menuIds.add(saveMenu(system.getId(), "角色管理", "/role", 3).getId());
            menuIds.add(saveMenu(system.getId(), "菜单管理", "/menu", 4).getId());
            menuIds.add(saveMenu(system.getId(), "字典管理", "/dict", 5).getId());
            SysMenu register = saveMenu(null, "挂号就诊", null, 2);
            menuIds.add(register.getId());
            menuIds.add(saveMenu(register.getId(), "挂号管理", "/registration", 1).getId());
            menuIds.add(saveMenu(register.getId(), "排班管理", "/schedule", 2).getId());
            menuIds.add(saveMenu(register.getId(), "叫号队列", "/queue", 3).getId());
            menuIds.add(saveMenu(register.getId(), "分诊管理", "/triage", 4).getId());
        } else {
            menuIds = sysMenuService.list().stream().map(SysMenu::getId).toList();
        }
        Long roleId;
        if (sysRoleService.count() == 0) {
            SysRole role = SysRole.builder().roleName("系统管理员").roleCode("ADMIN")
                    .remark("拥有全部菜单权限").enabled(true).build();
            sysRoleService.add(role, menuIds);
            roleId = role.getId();
        } else {
            roleId = sysRoleService.list().get(0).getId();
        }
        SysUser admin = sysUserService.getOne(com.mybatisflex.core.query.QueryWrapper.create()
                .eq("employee_no", "admin"));
        if (admin == null) {
            sysUserService.add(SysUser.builder().realName("系统管理员").employeeNo("admin")
                    .phone("13800000000").email("admin@medicloud.com")
                    .roleId(roleId).enabled(true).build(), "123456");
        } else {
            ensureDemoContact(admin, "13800000000", "admin@medicloud.com");
        }
    }

    private void ensureDemoContact(SysUser user, String phone, String email) {
        boolean changed = false;
        if (user.getPhone() == null || user.getPhone().isBlank()) {
            user.setPhone(phone);
            changed = true;
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            user.setEmail(email);
            changed = true;
        }
        if (changed) {
            sysUserService.updateById(user);
        }
    }

    /**
     * 保存一条菜单并返回已带主键的实体（便于连续构建父子层级）。
     *
     * @param parentId 父菜单主键，{@code null} 表示一级菜单
     * @param name     菜单名称
     * @param path     前端路由路径，一级目录可为 {@code null}
     * @param sort     同级排序号，升序
     * @return 保存后的菜单实体（含自增主键）
     */
    private SysMenu saveMenu(Long parentId, String name, String path, int sort) {
        SysMenu menu = SysMenu.builder().parentId(parentId).menuName(name).path(path)
                .sort(sort).enabled(true).build();
        sysMenuService.save(menu);
        return menu;
    }

    /**
     * 初始化基础字典（仅在字典表为空时执行）。
     *
     * <p>这些字典值与业务代码里的硬编码保持一致，改动时需同步检查：
     * 性别 1 男 / 2 女；时段 1 上午 / 2 下午 / 3 夜间；挂号类型 1 初诊 / 2 复诊
     * （预约挂号固定使用 {@code regType = "1"}）。</p>
     */
    private void initDicts() {
        if (sysDictService.count() > 0) {
            return;
        }
        saveDict("gender", "男", "1", 1);
        saveDict("gender", "女", "2", 2);
        saveDict("reg_period", "上午", "1", 1);
        saveDict("reg_period", "下午", "2", 2);
        saveDict("reg_period", "夜间", "3", 3);
        saveDict("reg_type", "初诊", "1", 1);
        saveDict("reg_type", "复诊", "2", 2);
    }

    /**
     * 写入一条字典项。
     *
     * @param type  字典类型（如 gender、reg_period、reg_type）
     * @param label 展示文案
     * @param value 实际存储值
     * @param sort  同类型内排序号
     */
    private void saveDict(String type, String label, String value, int sort) {
        sysDictService.save(SysDict.builder().dictType(type).dictLabel(label)
                .dictValue(value).sort(sort).enabled(true).build());
    }
}
