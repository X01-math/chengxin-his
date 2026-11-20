package com.neuedu.controller;

import com.neuedu.service.Assistant;
import com.neuedu.service.AuthService;
import com.neuedu.service.PatientPortalService;
import com.neuedu.vo.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;

/**
 * 患者门户与后端接口
 */
@RestController
@RequestMapping("/patient")
public class PatientPortalController {
    private final AuthService authService;
    private final PatientPortalService portalService;
    private final Assistant assistant;

    /**
     * 构造器注入，便于单元测试直接 new 出 Controller 并注入 Mock 依赖。
     *
     * @param authService   登录态与身份判定服务
     * @param portalService 患者端业务服务（档案、科室、医生、排班、挂号）
     * @param assistant     LangChain4j AI Service，用于医生推荐（同步与流式两种调用）
     */
    public PatientPortalController(AuthService authService, PatientPortalService portalService, Assistant assistant) {
        this.authService = authService;
        this.portalService = portalService;
        this.assistant = assistant;
    }

    //查询患者信息
    @GetMapping("profile")
    Result profile(@RequestHeader(value = "Authorization", required = false) String token) {
        Long patientId = patientId(token);
        return patientId == null ? Result.fail("请使用患者账号登录") : Result.success(portalService.profile(patientId));
    }

    //查询可用科室
    @GetMapping("departments")
    Result departments(@RequestHeader(value = "Authorization", required = false) String token) {
        return patientId(token) == null ? Result.fail("请使用患者账号登录") : Result.success(portalService.departments());
    }

    //根据科室id进行医生查询
    @GetMapping("doctors")
    Result doctors(Long deptId, @RequestHeader(value = "Authorization", required = false) String token) {
        return patientId(token) == null ? Result.fail("请使用患者账号登录") : Result.success(portalService.doctors(deptId));
    }

    //查询医生排班，根据科室id，医生id，日期查询
    @GetMapping("schedules")
    Result schedules(Long deptId, Long doctorId, LocalDate workDate,
                     @RequestHeader(value = "Authorization", required = false) String token) {
        return patientId(token) == null ? Result.fail("请使用患者账号登录") : Result.success(portalService.schedules(deptId, doctorId, workDate));
    }

    /**
     * 本人挂号记录查询。
     * @param status 挂号状态过滤，可为空；取值见字典：1 已挂号、2 已就诊、3 已取消
     * @param token  登录令牌
     * @return 成功时 data 为 {RegistrationVO} 列表，按 id 倒序
     */
    @GetMapping("registrations")
    Result registrations(String status, @RequestHeader(value = "Authorization", required = false) String token) {
        Long patientId = patientId(token);
        return patientId == null ? Result.fail("请使用患者账号登录") : Result.success(portalService.registrations(patientId, status));
    }

    /**
     * 预约挂号：按排班 id 为当前患者创建一条挂号记录。
     *
     * <p>业务校验全部下沉到 {@link PatientPortalService#book}：排班存在且启用、未过期、
     * 医生启用、本人同时段未重复挂号、号源原子扣减。此处只负责把业务异常翻译成前端可读的失败提示。</p>
     *
     * @param scheduleId 排班主键
     * @param token      登录令牌
     * @return 成功时 data 为本次挂号详情（{@code RegistrationVO}），message 为"预约挂号成功"；
     *         业务校验不通过时返回失败及具体原因
     */
    @PostMapping("book")
    Result book(Long scheduleId, @RequestHeader(value = "Authorization", required = false) String token) {
        Long patientId = patientId(token);
        if (patientId == null) {
            return Result.fail("请使用患者账号登录");
        }
        try {
            return Result.success(portalService.book(patientId, scheduleId), "预约挂号成功");
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 模拟支付挂号费。
     *
     * @param paymentNo 支付单号
     * @param token     登录令牌，必须为患者账号
     * @return 成功时 data 为支付单，message 为"支付成功"
     */
    @PostMapping("payment/mockPay")
    Result mockPay(String paymentNo, @RequestHeader(value = "Authorization", required = false) String token) {
        Long patientId = patientId(token);
        if (patientId == null) {
            return Result.fail("请使用患者账号登录");
        }
        try {
            return Result.success(portalService.mockPay(patientId, paymentNo), "支付成功");
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 创建支付宝当面付二维码。
     *
     * @param paymentNo 支付单号
     * @param token     登录令牌，必须为患者账号
     * @return 成功时 data 含 qrCode，可直接生成支付二维码
     */
    @PostMapping("payment/alipay/qrcode")
    Result alipayQrCode(String paymentNo, @RequestHeader(value = "Authorization", required = false) String token) {
        Long patientId = patientId(token);
        if (patientId == null) {
            return Result.fail("请使用患者账号登录");
        }
        try {
            return Result.success(portalService.createAlipayQrCode(patientId, paymentNo));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 创建支付宝网页收银台支付表单。
     *
     * @param paymentNo 支付单号
     * @param token     登录令牌，必须为患者账号
     * @return 成功时 data 含支付宝自动提交表单 HTML
     */
    @PostMapping("payment/alipay/page")
    Result alipayPage(String paymentNo, @RequestHeader(value = "Authorization", required = false) String token) {
        Long patientId = patientId(token);
        if (patientId == null) {
            return Result.fail("请使用患者账号登录");
        }
        try {
            return Result.success(portalService.createAlipayPage(patientId, paymentNo));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 查询支付宝支付结果。
     *
     * @param paymentNo 支付单号
     * @param token     登录令牌，必须为患者账号
     * @return 最新支付单
     */
    @PostMapping("payment/alipay/query")
    Result alipayQuery(String paymentNo, @RequestHeader(value = "Authorization", required = false) String token) {
        Long patientId = patientId(token);
        if (patientId == null) {
            return Result.fail("请使用患者账号登录");
        }
        try {
            return Result.success(portalService.queryAlipayPayment(patientId, paymentNo));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 取消本人挂号。
     * <p>自动校验归属（只能取消自己的记录）、当前状态（仅"已挂号"可取消）、就诊日期（已过则不可取消），
     * 成功后关闭未支付订单或退款已支付订单，并回补对应排班号源。</p>
     * @param id    挂号记录主键
     * @param token 登录令牌
     * @return 成功时 message 为"挂号已取消"；校验失败返回具体原因
     */
    @PostMapping("cancel")
    Result cancel(Long id, @RequestHeader(value = "Authorization", required = false) String token) {
        Long patientId = patientId(token);
        if (patientId == null) {
            return Result.fail("请使用患者账号登录");
        }
        try {
            portalService.cancel(patientId, id);
            return Result.success(true, "挂号已取消");
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * AI 医生推荐（流式输出）。
     * @param symptoms  患者症状或就诊需求，必填，长度 ≤ 2000
     * @param sessionId 前端生成的会话标识，必填，仅允许字母/数字/短横线，长度 1–64
     * @param token     登录令牌，必须为患者账号
     * @return 流式响应体；参数校验不通过时返回无响应体的 400（前端只能按状态码做泛化提示）
     */
    @PostMapping(value = "recommend/stream", produces = org.springframework.http.MediaType.APPLICATION_OCTET_STREAM_VALUE)
    org.springframework.http.ResponseEntity<org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody>
    recommendStream(@RequestParam String symptoms, @RequestParam(required = false) String sessionId,
                     @RequestHeader(value = "Authorization", required = false) String token) {
        String validation = validateRecommendation(symptoms, sessionId, token);
        if (validation != null) {
            return org.springframework.http.ResponseEntity.badRequest().build();
        }
        String namespace = UUID.nameUUIDFromBytes(token.getBytes(StandardCharsets.UTF_8)).toString();
        String memoryId = "his-patient-recommend:" + namespace + ":" + sessionId;
        return org.springframework.http.ResponseEntity.ok().contentType(org.springframework.http.MediaType.APPLICATION_OCTET_STREAM)
                .body((org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody) outputStream -> {
                    java.util.concurrent.CountDownLatch completed = new java.util.concurrent.CountDownLatch(1);
                    java.util.concurrent.atomic.AtomicReference<Throwable> failure = new java.util.concurrent.atomic.AtomicReference<>();
                    assistant.chatStream(memoryId, recommendationContext(symptoms))
                            .onPartialResponse(text -> {
                                try {
                                    outputStream.write(text.getBytes(StandardCharsets.UTF_8));
                                    outputStream.flush();
                                } catch (java.io.IOException e) {
                                    failure.set(e);
                                }
                            }).onCompleteResponse(response -> completed.countDown())
                            .onError(error -> { failure.set(error); completed.countDown(); }).start();
                    try {
                        completed.await();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("AI 流式响应已中断", e);
                    }
                    if (failure.get() != null) {
                        throw new RuntimeException("AI 流式响应失败", failure.get());
                    }
                });
    }

    /**
     * AI 医生推荐（一次性返回，流式接口的降级方案）。
     *
     * <p>与 {@code recommend/stream} 使用同一套记忆 key 规则与同一段提示词，
     * 因此两种调用方式可以共享同一会话上下文。</p>
     *
     * @param symptoms  患者症状或就诊需求，必填，长度 ≤ 2000
     * @param sessionId 前端生成的会话标识，必填
     * @param token     登录令牌，必须为患者账号
     * @return 成功时 data 为模型完整回答文本；校验失败返回失败及原因
     */
    @PostMapping("recommend")
    Result recommend(@RequestParam String symptoms, @RequestParam(required = false) String sessionId,
                     @RequestHeader(value = "Authorization", required = false) String token) {
        String validation = validateRecommendation(symptoms, sessionId, token);
        if (validation != null) {
            return Result.fail(validation);
        }
        String namespace = UUID.nameUUIDFromBytes(token.getBytes(StandardCharsets.UTF_8)).toString();
        return Result.success(assistant.chat("his-patient-recommend:" + namespace + ":" + sessionId, recommendationContext(symptoms)));
    }

    /**
     * 医生推荐接口的公共参数校验（同步、流式两个接口共用，保证规则一致）。
     *
     * @param symptoms  症状描述，非空且 ≤ 2000 字
     * @param sessionId 会话标识，必须匹配 {@code [a-zA-Z0-9-]{1,64}}
     * @param token     登录令牌，且必须是患者身份
     * @return 校验通过返回 {@code null}；不通过返回可直接展示给用户的中文提示
     */
    private String validateRecommendation(String symptoms, String sessionId, String token) {
        if (patientId(token) == null) return "请使用患者账号登录";
        if (symptoms == null || symptoms.isBlank() || symptoms.length() > 2000) return "请描述您的症状或就诊需求，内容不能超过 2000 字";
        if (sessionId == null || !sessionId.matches("[a-zA-Z0-9-]{1,64}")) return "会话标识无效，请开始新会话";
        return null;
    }

    /**
     * 组装医生推荐的提示词：把库里的真实医生与排班数据注入上下文，抑制模型编造。
     *
     * <p>当前实现每次调用都序列化全量医生 + 全部未来排班，数据量增大后 prompt 会明显变长；
     * 同时明确约束"不得编造名单之外的医生、不作诊断、不开药、急症先提示 120"。</p>
     *
     * @param symptoms 患者症状或就诊需求原文
     * @return 完整的用户消息文本（含系统约束 + 医生数据 + 排班数据 + 患者需求）
     */
    private String recommendationContext(String symptoms) {
        return "你是医院就医导航助手。根据患者需求从下面真实存在的医生中推荐合适的科室和医生，"
                + "结合职称、医生简介和未来排班说明理由。不得编造名单之外的医生，不作疾病诊断，不开药。"
                + "若出现胸痛、呼吸困难、意识不清等急症，应先提示立即拨打120或前往急诊。\n"
                + "医生数据：" + portalService.doctors(null) + "\n排班数据：" + portalService.schedules(null, null, null)
                + "\n患者需求：" + symptoms.trim();
    }

    /**
     * 患者身份解析：只有"角色为 PATIENT 且绑定了患者档案"的账号才返回患者主键。
     *
     * <p>这是患者端所有接口的统一门禁，返回 {@code null} 表示调用方不是患者。</p>
     *
     * @param token 登录令牌
     * @return 患者主键（{@code sys_user.patient_id}）；非患者或登录失效返回 {@code null}
     */
    private Long patientId(String token) {
        return "PATIENT".equals(authService.userType(token)) ? authService.currentUser(token).getPatientId() : null;
    }
}
