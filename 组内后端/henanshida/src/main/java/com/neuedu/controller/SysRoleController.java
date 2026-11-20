package com.neuedu.controller;

import com.neuedu.entity.SysRole;
import com.neuedu.service.SysRoleService;
import com.neuedu.vo.Result;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/sysRole")
public class SysRoleController {
    @Resource
    private SysRoleService sysRoleService;

    @GetMapping("list")
    Result list(Integer pageNo, Integer pageSize, String roleName, Boolean enabled) {
        return Result.success(sysRoleService.list(pageNo, pageSize, roleName, enabled));
    }

    @GetMapping("listAll")
    Result listAll() {
        return Result.success(sysRoleService.listAll());
    }

    @GetMapping("getInfo")
    Result getInfo(Long id) {
        return Result.success(sysRoleService.getDetail(id));
    }

    @PostMapping("add")
    Result add(SysRole role, @org.springframework.web.bind.annotation.RequestParam(value = "menuIds", required = false) List<Long> menuIds) {
        return Result.success(sysRoleService.add(role, menuIds), "添加角色成功");
    }

    @PostMapping("update")
    Result update(SysRole role, @org.springframework.web.bind.annotation.RequestParam(value = "menuIds", required = false) List<Long> menuIds) {
        return Result.success(sysRoleService.update(role, menuIds), "修改角色成功");
    }

    @PostMapping("del")
    Result remove(Long id, Boolean enabled) {
        return Result.success(sysRoleService.updateById(SysRole.builder().id(id).enabled(enabled).build()),
                enabled ? "启用角色成功" : "删除角色成功");
    }
}
