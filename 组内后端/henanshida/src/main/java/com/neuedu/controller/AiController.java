package com.neuedu.controller;

import com.neuedu.service.Assistant;
import com.neuedu.service.AuthService;
import com.neuedu.vo.Result;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * AI 对话接口（通用助手），统一前缀 {@code /ai}。
 */
@RestController
@RequestMapping("/ai")
public class AiController {
    @Resource
    private Assistant assistant;
    @Resource
    private AuthService authService;

    /**
     * AI 对话——流式输出。
     * @param message   用户消息，必填，长度 ≤ 4000 字符
     * @param sessionId 前端会话标识，必填，仅允许字母/数字/短横线，长度 1–64
     * @param token     登录令牌，必须有效
     * @return 流式响应体；校验不通过时返回无响应体的 400
     */
    @PostMapping(value = "chat/stream", produces = org.springframework.http.MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public org.springframework.http.ResponseEntity<org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody> chatStream(@RequestParam String message,
                @RequestParam(required = false) String sessionId,
                @RequestHeader(value = "Authorization", required = false) String token) {
        Result validation = validate(message, sessionId, token);
        if (validation != null) {
            return org.springframework.http.ResponseEntity.badRequest().build();
        }
        String userNamespace = UUID.nameUUIDFromBytes(token.getBytes(StandardCharsets.UTF_8)).toString();
        String memoryId = "his-ai:" + userNamespace + ":" + sessionId;
        return org.springframework.http.ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.APPLICATION_OCTET_STREAM)
                .body(stream(memoryId, message.trim()));
    }

    /**
     * 把 LangChain4j 的 {@code TokenStream} 适配成 Servlet 的 {@code StreamingResponseBody}。
     * @param memoryId 会话记忆 key（含业务前缀 + 用户命名空间 + 前端 sessionId）
     * @param message  已 trim 的用户消息
     * @return 可直接作为响应体返回的流式写出逻辑
     */
    public org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody stream(String memoryId, String message) {
        return outputStream -> {
            java.util.concurrent.CountDownLatch completed = new java.util.concurrent.CountDownLatch(1);
            java.util.concurrent.atomic.AtomicReference<Throwable> failure = new java.util.concurrent.atomic.AtomicReference<>();
            assistant.chatStream(memoryId, message)
                    .onPartialResponse(text -> {
                        try {
                            outputStream.write(text.getBytes(StandardCharsets.UTF_8));
                            outputStream.flush();
                        } catch (java.io.IOException e) {
                            failure.set(e);
                        }
                    })
                    .onCompleteResponse(response -> completed.countDown())
                    .onError(error -> { failure.set(error); completed.countDown(); })
                    .start();
            try {
                completed.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("AI 流式响应已中断", e);
            }
            if (failure.get() != null) {
                throw new RuntimeException("AI 流式响应失败", failure.get());
            }
        };
    }

    /**
     * 流式接口的参数校验（与同步接口的规则保持一致）。
     *
     * @param message   用户消息
     * @param sessionId 会话标识
     * @param token     登录令牌
     * @return 校验通过返回 {@code null}，否则返回失败结果（内含中文提示）
     */
    private Result validate(String message, String sessionId, String token) {
        if (authService.current(token) == null) return Result.fail("登录状态已失效，请重新登录");
        if (message == null || message.isBlank()) return Result.fail("请输入要咨询的内容");
        if (message.length() > 4000) return Result.fail("单次消息不能超过 4000 个字符");
        if (sessionId == null || !sessionId.matches("[a-zA-Z0-9-]{1,64}")) return Result.fail("会话标识无效，请开始新会话");
        return null;
    }

    /**
     * AI 对话——同步一次性返回。
     * @param message   用户消息，必填，长度 ≤ 4000 字符
     * @param sessionId 前端会话标识，必填
     * @param token     登录令牌，必须有效
     * @return 成功时 data 为模型完整回答；校验失败时返回失败及原因
     */
    @PostMapping("chat")
    public Result chat(@RequestParam String message,
                @RequestParam(required = false) String sessionId,
                @RequestHeader(value = "Authorization", required = false) String token) {
        if (authService.current(token) == null) {
            return Result.fail("登录状态已失效，请重新登录");
        }
        if (message == null || message.isBlank()) {
            return Result.fail("请输入要咨询的内容");
        }
        if (message.length() > 4000) {
            return Result.fail("单次消息不能超过 4000 个字符");
        }
        if (sessionId == null || !sessionId.matches("[a-zA-Z0-9-]{1,64}")) {
            return Result.fail("会话标识无效，请开始新会话");
        }
        String userNamespace = UUID.nameUUIDFromBytes(token.getBytes(StandardCharsets.UTF_8)).toString();
        String answer = assistant.chat("his-ai:" + userNamespace + ":" + sessionId, message.trim());
        return Result.success(answer);
    }
}
