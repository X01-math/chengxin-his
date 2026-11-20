package com.neuedu.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.entity.SysRole;
import com.neuedu.entity.SysRoleMenu;
import com.neuedu.mapper.SysRoleMapper;
import com.neuedu.mapper.SysRoleMenuMapper;
import com.neuedu.service.SysRoleService;
import com.neuedu.vo.RoleVO;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {
    @Resource
    private SysRoleMenuMapper sysRoleMenuMapper;

    @Override
    public Page<SysRole> list(Integer pageNo, Integer pageSize, String roleName, Boolean enabled) {
        QueryWrapper wrapper = QueryWrapper.create();
        if (StringUtils.isNotBlank(roleName)) {
            wrapper.like("role_name", roleName.trim());
        }
        if (enabled != null) {
            wrapper.eq("enabled", enabled);
        }
        wrapper.orderBy("id", true);
        return this.page(Page.of(pageNo == null ? 1 : pageNo, pageSize == null ? 10 : pageSize), wrapper);
    }

    @Override
    public List<SysRole> listAll() {
        return this.list(QueryWrapper.create().eq("enabled", true).orderBy("id", true));
    }

    @Override
    public RoleVO getDetail(Long id) {
        SysRole role = this.getById(id);
        if (role == null) {
            return null;
        }
        RoleVO result = new RoleVO();
        BeanUtils.copyProperties(role, result);
        result.setMenuIds(sysRoleMenuMapper.selectListByQuery(QueryWrapper.create().eq("role_id", id))
                .stream().map(SysRoleMenu::getMenuId).toList());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean add(SysRole role, List<Long> menuIds) {
        boolean saved = this.save(role);
        if (saved) {
            saveMenus(role.getId(), menuIds);
        }
        return saved;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean update(SysRole role, List<Long> menuIds) {
        boolean updated = this.updateById(role);
        if (updated) {
            sysRoleMenuMapper.deleteByQuery(QueryWrapper.create().eq("role_id", role.getId()));
            saveMenus(role.getId(), menuIds);
        }
        return updated;
    }

    private void saveMenus(Long roleId, List<Long> menuIds) {
        for (Long menuId : menuIds == null ? Collections.<Long>emptyList() : menuIds) {
            sysRoleMenuMapper.insert(SysRoleMenu.builder().roleId(roleId).menuId(menuId).build());
        }
    }
}
