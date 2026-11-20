package com.neuedu.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.entity.SysDict;
import com.neuedu.mapper.SysDictMapper;
import com.neuedu.service.SysDictService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysDictServiceImpl extends ServiceImpl<SysDictMapper, SysDict> implements SysDictService {
    @Override
    public Page<SysDict> list(Integer pageNo, Integer pageSize, String dictType, String dictLabel, Boolean enabled) {
        QueryWrapper wrapper = QueryWrapper.create();
        if (StringUtils.isNotBlank(dictType)) {
            wrapper.like("dict_type", dictType.trim());
        }
        if (StringUtils.isNotBlank(dictLabel)) {
            wrapper.like("dict_label", dictLabel.trim());
        }
        if (enabled != null) {
            wrapper.eq("enabled", enabled);
        }
        wrapper.orderBy("dict_type", true).orderBy("sort", true).orderBy("id", false);
        return this.page(Page.of(pageNo == null ? 1 : pageNo, pageSize == null ? 10 : pageSize), wrapper);
    }

    @Override
    public List<SysDict> listByType(String dictType) {
        return this.list(QueryWrapper.create()
                .eq("dict_type", dictType)
                .eq("enabled", true)
                .orderBy("sort", true).orderBy("id", true));
    }
}
