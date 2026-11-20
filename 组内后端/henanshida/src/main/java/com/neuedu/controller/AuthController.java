package com.neuedu.controller;

import com.neuedu.service.AuthService;
import com.neuedu.vo.Result;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Resource
    private AuthService authService;

    @PostMapping("login")
    Result login(String phone, String email) {
        Map<String, Object> result = authService.login(phone, email);
        return result == null ? Result.fail("手机号或邮箱错误，或账号已停用") : Result.success(result, "登录成功");
    }

    @GetMapping("me")
    Result me(@RequestHeader(value = "Authorization", required = false) String token) {
        Map<String, Object> result = authService.current(token);
        return result == null ? Result.fail("登录状态已失效") : Result.success(result);
    }

    @GetMapping("menus")
    Result menus(@RequestHeader(value = "Authorization", required = false) String token) {
        return Result.success(authService.menus(token));
    }

    @PostMapping("logout")
    Result logout(@RequestHeader(value = "Authorization", required = false) String token) {
        authService.logout(token);
        return Result.success(true, "退出成功");
    }
}
