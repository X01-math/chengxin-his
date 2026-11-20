package com.neuedu.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.entity.SysUser;
import com.neuedu.mapper.SysUserMapper;
import com.neuedu.service.SysUserService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 医护人员表 服务层实现。
 *
 * @author wangyu
 * @since 2026-11-09
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Resource
    PasswordEncoder passwordEncoder;
    @Override
    public Page<SysUser> list(Integer pageNo, Integer pageSize, String realName, Boolean enabled) {
        QueryWrapper queryWrapper = new QueryWrapper();
        if (StringUtils.isNotBlank(realName)) {
            queryWrapper.like("real_name", realName.trim());
        }
        if (enabled != null) {
            queryWrapper.eq("enabled", enabled);
        }
        queryWrapper.orderBy("id", true);
        return this.page(Page.of(pageNo, pageSize), queryWrapper);
    }

    @Override
    public boolean check(String column, String value, Long id) {
        QueryWrapper wrapper = QueryWrapper.create();
        wrapper.eq(column, value);
        if (null != id) {
            wrapper.ne("id", id);
        }
        return this.count(wrapper) == 0;
    }

    @Override
    public boolean add(SysUser sysUser, String password) {
        String encode = passwordEncoder.encode(password);
        sysUser.setPassword(encode);
        return this.save(sysUser);
    }

    @Override
    public boolean update(SysUser sysUser, String password) {
        if (StringUtils.isBlank(password)) {
            sysUser.setPassword(null);
        } else {
            sysUser.setPassword(passwordEncoder.encode(password));
            sysUser.setPwdUpdateTime(java.time.LocalDateTime.now());
        }
        return this.updateById(sysUser);
    }

    @Override
    public List<SysUser> getByDept(Long deptId) {
        QueryWrapper wrapper = new QueryWrapper();
        wrapper.eq("dept_id", deptId)
                .eq("enabled", true);
        return this.list(wrapper);
    }
}
