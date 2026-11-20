package com.neuedu.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;
import com.neuedu.entity.SysRole;
import com.neuedu.vo.RoleVO;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {
    Page<SysRole> list(Integer pageNo, Integer pageSize, String roleName, Boolean enabled);
    List<SysRole> listAll();
    RoleVO getDetail(Long id);
    boolean add(SysRole role, List<Long> menuIds);
    boolean update(SysRole role, List<Long> menuIds);
}
