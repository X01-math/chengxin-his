package com.neuedu.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;
import com.neuedu.entity.SysDict;

import java.util.List;

public interface SysDictService extends IService<SysDict> {
    Page<SysDict> list(Integer pageNo, Integer pageSize, String dictType, String dictLabel, Boolean enabled);
    List<SysDict> listByType(String dictType);
}
