package com.neuedu.controller;

import com.neuedu.entity.SysMenu;
import com.neuedu.service.SysMenuService;
import com.neuedu.vo.Result;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sysMenu")
public class SysMenuController {
    @Resource
    private SysMenuService sysMenuService;

    @GetMapping("list")
    Result list() {
        return Result.success(sysMenuService.listAll(false));
    }

    @GetMapping("getInfo")
    Result getInfo(Long id) {
        return Result.success(sysMenuService.getById(id));
    }

    @PostMapping("add")
    Result add(SysMenu menu) {
        return Result.success(sysMenuService.save(menu), "添加菜单成功");
    }

    @PostMapping("update")
    Result update(SysMenu menu) {
        return Result.success(sysMenuService.updateById(menu), "修改菜单成功");
    }

    @PostMapping("del")
    Result remove(Long id, Boolean enabled) {
        return Result.success(sysMenuService.updateById(SysMenu.builder().id(id).enabled(enabled).build()),
                enabled ? "启用菜单成功" : "删除菜单成功");
    }
}
