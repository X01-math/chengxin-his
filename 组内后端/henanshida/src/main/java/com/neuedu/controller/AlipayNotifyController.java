package com.neuedu.controller;

import com.neuedu.service.PatientPaymentService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/alipay")
public class AlipayNotifyController {
    private final PatientPaymentService paymentService;

    public AlipayNotifyController(PatientPaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("notify")
    String notifyPaid(@RequestParam Map<String, String> params) {
        return paymentService.handleAlipayNotify(params);
    }
}
