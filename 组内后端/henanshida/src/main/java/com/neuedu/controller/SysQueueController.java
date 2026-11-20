package com.neuedu.controller;

import com.neuedu.service.SysQueueService;
import com.neuedu.vo.QueueVO;
import com.neuedu.vo.Result;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sysQueue")
public class SysQueueController {
    @Resource
    private SysQueueService sysQueueService;

    @GetMapping("list")
    Result list(Integer pageNo, Integer pageSize, String patientName, String status) {
        return Result.success(sysQueueService.list(pageNo, pageSize, patientName, status));
    }

    @PostMapping("callNext")
    Result callNext() {
        QueueVO result = sysQueueService.callNext();
        return result == null ? Result.fail("当前没有等待叫号的患者") : Result.success(result, "叫号成功");
    }

    @PostMapping("call")
    Result call(Long id) {
        QueueVO result = sysQueueService.call(id);
        return result == null ? Result.fail("该患者当前不能叫号") : Result.success(result, "叫号成功");
    }

    @PostMapping("pass")
    Result pass(Long id) {
        return Result.success(sysQueueService.pass(id), "已过号");
    }

    @PostMapping("complete")
    Result complete(Long id) {
        return Result.success(sysQueueService.complete(id), "完成就诊成功");
    }
}
