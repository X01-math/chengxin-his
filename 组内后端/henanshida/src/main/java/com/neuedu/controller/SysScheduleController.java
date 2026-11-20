package com.neuedu.controller;

import com.neuedu.entity.SysSchedule;
import com.neuedu.service.SysScheduleService;
import com.neuedu.vo.Result;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/sysSchedule")
public class SysScheduleController {
    @Resource
    private SysScheduleService sysScheduleService;

    @GetMapping("list")
    Result list(Integer pageNo, Integer pageSize, Long doctorId, LocalDate workDate, Boolean enabled) {
        return Result.success(sysScheduleService.list(pageNo, pageSize, doctorId, workDate, enabled));
    }

    @GetMapping("getInfo")
    Result getInfo(Long id) {
        return Result.success(sysScheduleService.getById(id));
    }

    @GetMapping("check")
    Result check(Long doctorId, LocalDate workDate, String period, Long id) {
        return Result.success(sysScheduleService.check(doctorId, workDate, period, id));
    }

    @PostMapping("add")
    Result add(SysSchedule schedule) {
        boolean success = sysScheduleService.add(schedule);
        return success ? Result.success(true, "添加排班成功") : Result.fail("医生不存在");
    }

    @PostMapping("update")
    Result update(SysSchedule schedule) {
        boolean success = sysScheduleService.updateSchedule(schedule);
        return success ? Result.success(true, "修改排班成功") : Result.fail("医生不存在");
    }

    @PostMapping("del")
    Result remove(Long id, Boolean enabled) {
        return Result.success(sysScheduleService.updateById(SysSchedule.builder().id(id).enabled(enabled).build()),
                enabled ? "启用排班成功" : "删除排班成功");
    }
}
