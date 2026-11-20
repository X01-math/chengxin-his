package com.neuedu.controller;

import com.neuedu.entity.SysDict;
import com.neuedu.service.SysDictService;
import com.neuedu.vo.Result;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sysDict")
public class SysDictController {
    @Resource
    private SysDictService sysDictService;

    @GetMapping("list")
    Result list(Integer pageNo, Integer pageSize, String dictType, String dictLabel, Boolean enabled) {
        return Result.success(sysDictService.list(pageNo, pageSize, dictType, dictLabel, enabled));
    }

    @GetMapping("listByType")
    Result listByType(String dictType) {
        return Result.success(sysDictService.listByType(dictType));
    }

    @GetMapping("getInfo")
    Result getInfo(Long id) {
        return Result.success(sysDictService.getById(id));
    }

    @PostMapping("add")
    Result add(SysDict dict) {
        return Result.success(sysDictService.save(dict), "添加字典成功");
    }

    @PostMapping("update")
    Result update(SysDict dict) {
        return Result.success(sysDictService.updateById(dict), "修改字典成功");
    }

    @PostMapping("del")
    Result remove(Long id, Boolean enabled) {
        return Result.success(sysDictService.updateById(SysDict.builder().id(id).enabled(enabled).build()),
                enabled ? "启用字典成功" : "删除字典成功");
    }
}
