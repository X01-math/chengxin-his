package com.neuedu.controller;

import com.neuedu.entity.SysTriage;
import com.neuedu.service.SysTriageService;
import com.neuedu.vo.Result;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sysTriage")
public class SysTriageController {
    @Resource
    private SysTriageService sysTriageService;

    @GetMapping("list")
    Result list(Integer pageNo, Integer pageSize, String patientName, String status) {
        return Result.success(sysTriageService.list(pageNo, pageSize, patientName, status));
    }

    @PostMapping("save")
    Result save(SysTriage triage) {
        boolean success = sysTriageService.saveTriage(triage);
        return success ? Result.success(true, "分诊保存成功") : Result.fail("仅待就诊的挂号记录可以分诊");
    }
}
