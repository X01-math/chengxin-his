package com.neuedu.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.entity.SysMenu;
import com.neuedu.entity.SysRoleMenu;
import com.neuedu.mapper.SysMenuMapper;
import com.neuedu.mapper.SysRoleMenuMapper;
import com.neuedu.service.SysMenuService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {
    @Resource
    private SysRoleMenuMapper sysRoleMenuMapper;

    @Override
    public List<SysMenu> listAll(boolean onlyEnabled) {
        QueryWrapper wrapper = QueryWrapper.create();
        if (onlyEnabled) {
            wrapper.eq("enabled", true);
        }
        wrapper.orderBy("parent_id", true).orderBy("sort", true).orderBy("id", true);
        return this.list(wrapper);
    }

    @Override
    public List<SysMenu> listByRole(Long roleId) {
        if (roleId == null) {
            return Collections.emptyList();
        }
        List<SysRoleMenu> relations = sysRoleMenuMapper.selectListByQuery(
                QueryWrapper.create().eq("role_id", roleId));
        if (relations.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> menuIds = relations.stream().map(SysRoleMenu::getMenuId).toList();
        QueryWrapper wrapper = QueryWrapper.create()
                .in("id", menuIds)
                .eq("enabled", true)
                .orderBy("parent_id", true).orderBy("sort", true).orderBy("id", true);
        return this.list(wrapper);
    }
}
