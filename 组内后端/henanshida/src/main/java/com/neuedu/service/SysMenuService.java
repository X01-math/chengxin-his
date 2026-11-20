package com.neuedu.service;

import com.mybatisflex.core.service.IService;
import com.neuedu.entity.SysMenu;

import java.util.List;

public interface SysMenuService extends IService<SysMenu> {
    List<SysMenu> listAll(boolean onlyEnabled);
    List<SysMenu> listByRole(Long roleId);
}
