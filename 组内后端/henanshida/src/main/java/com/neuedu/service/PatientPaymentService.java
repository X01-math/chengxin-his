package com.neuedu.service;

import com.mybatisflex.core.query.QueryWrapper;
import com.neuedu.entity.SysPayment;
import com.neuedu.entity.SysRegistration;
import com.neuedu.mapper.SysPaymentMapper;
import com.neuedu.vo.RegistrationVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 患者挂号支付服务：为挂号记录创建支付单，并支持模拟支付、支付宝当面付二维码、异步通知、订单查询和退款。
 *
 * <p>未配置支付宝环境变量时自动使用 {@code MOCK} 渠道；配置完整后新支付单会使用 {@code ALIPAY} 渠道。</p>
 */
@Service
public class PatientPaymentService {
    private final SysPaymentMapper paymentMapper;
    private final AlipayOpenApiClient alipayClient;

    public PatientPaymentService(SysPaymentMapper paymentMapper, AlipayOpenApiClient alipayClient) {
        this.paymentMapper = paymentMapper;
        this.alipayClient = alipayClient;
    }

    public SysPayment create(SysRegistration registration) {
        SysPayment existing = getByRegistrationId(registration.getId());
        if (existing != null) {
            return existing;
        }
        LocalDateTime now = LocalDateTime.now();
        SysPayment payment = SysPayment.builder()
                .paymentNo(generateNo("PAY"))
                .registrationId(registration.getId())
                .patientId(registration.getPatientId())
                .amount(registration.getRegFee() == null ? BigDecimal.ZERO : registration.getRegFee())
                .channel(alipayClient.configured() ? "ALIPAY" : "MOCK")
                .status(SysPayment.UNPAID)
                .createTime(now)
                .updateTime(now)
                .build();
        paymentMapper.insert(payment);
        return payment;
    }

    public RegistrationVO attachPayment(RegistrationVO registration) {
        if (registration == null) {
            return null;
        }
        attachPaymentFields(registration, getByRegistrationId(registration.getId()));
        return registration;
    }

    public List<RegistrationVO> attachPayments(List<RegistrationVO> registrations) {
        if (registrations == null || registrations.isEmpty()) {
            return registrations == null ? List.of() : registrations;
        }
        List<Long> registrationIds = registrations.stream().map(RegistrationVO::getId).toList();
        Map<Long, SysPayment> paymentMap = paymentMapper.selectListByQuery(QueryWrapper.create()
                        .in("registration_id", registrationIds)).stream()
                .collect(Collectors.toMap(SysPayment::getRegistrationId, Function.identity(), (a, b) -> a));
        registrations.forEach(item -> attachPaymentFields(item, paymentMap.get(item.getId())));
        return registrations;
    }

    public Map<String, Object> createAlipayQrCode(Long patientId, String paymentNo) {
        SysPayment payment = requireOwnedPayment(patientId, paymentNo);
        if (SysPayment.PAID.equals(payment.getStatus())) {
            return paymentResult(payment, null);
        }
        if (!SysPayment.UNPAID.equals(payment.getStatus())) {
            throw new IllegalArgumentException("当前订单不可支付");
        }
        Map<String, Object> response = alipayClient.precreate(payment.getPaymentNo(), payment.getAmount());
        return paymentResult(payment, (String) response.get("qr_code"));
    }

    /**
     * 创建支付宝网页收银台支付表单。
     *
     * @param patientId 患者主键，来自登录态
     * @param paymentNo 支付单号
     * @return 含支付宝自动提交表单 HTML 的 Map
     */
    public Map<String, Object> createAlipayPage(Long patientId, String paymentNo) {
        SysPayment payment = requireOwnedPayment(patientId, paymentNo);
        if (SysPayment.PAID.equals(payment.getStatus())) {
            return paymentResult(payment, null);
        }
        if (!SysPayment.UNPAID.equals(payment.getStatus())) {
            throw new IllegalArgumentException("当前订单不可支付");
        }
        String html = alipayClient.pagePay(payment.getPaymentNo(), payment.getAmount(), null);
        Map<String, Object> result = paymentResult(payment, null);
        result.put("html", html);
        return result;
    }

    public SysPayment queryAlipayPayment(Long patientId, String paymentNo) {
        SysPayment payment = requireOwnedPayment(patientId, paymentNo);
        if (SysPayment.PAID.equals(payment.getStatus())) {
            return payment;
        }
        Map<String, Object> response = alipayClient.query(payment.getPaymentNo());
        Object tradeStatus = response.get("trade_status");
        if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
            markPaid(payment, (String) response.get("trade_no"));
        }
        return payment;
    }

    public String handleAlipayNotify(Map<String, String> params) {
        if (!alipayClient.verifyNotify(params)) {
            return "failure";
        }
        String paymentNo = params.get("out_trade_no");
        String tradeNo = params.get("trade_no");
        String tradeStatus = params.get("trade_status");
        SysPayment payment = getOne(QueryWrapper.create().eq("payment_no", paymentNo));
        if (payment == null) {
            return "failure";
        }
        if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
            markPaid(payment, tradeNo);
        }
        return "success";
    }

    public SysPayment mockPay(Long patientId, String paymentNo) {
        SysPayment payment = requireOwnedPayment(patientId, paymentNo);
        if ("ALIPAY".equals(payment.getChannel())) {
            throw new IllegalArgumentException("支付宝订单请扫码支付");
        }
        if (SysPayment.PAID.equals(payment.getStatus())) {
            return payment;
        }
        if (!SysPayment.UNPAID.equals(payment.getStatus())) {
            throw new IllegalArgumentException("当前订单不可支付");
        }
        markPaid(payment, generateNo("MOCK"));
        return payment;
    }

    public void closeOrRefund(Long patientId, Long registrationId, String reason) {
        SysPayment payment = getByRegistrationId(registrationId);
        if (payment == null || !patientId.equals(payment.getPatientId())) {
            return;
        }
        if (SysPayment.UNPAID.equals(payment.getStatus())) {
            closeAlipayTradeIfNecessary(payment);
            markClosed(payment, reason);
        } else if (SysPayment.PAID.equals(payment.getStatus())) {
            if ("ALIPAY".equals(payment.getChannel())) {
                refundWithAlipay(payment, reason);
            }
            markRefunded(payment, reason);
        }
    }

    private void markPaid(SysPayment payment, String tradeNo) {
        if (SysPayment.PAID.equals(payment.getStatus())) {
            return;
        }
        payment.setStatus(SysPayment.PAID);
        payment.setTransactionNo(tradeNo);
        payment.setPayTime(LocalDateTime.now());
        payment.setUpdateTime(LocalDateTime.now());
        paymentMapper.update(payment);
    }

    private void markClosed(SysPayment payment, String reason) {
        payment.setStatus(SysPayment.CLOSED);
        payment.setRefundReason(reason);
        payment.setUpdateTime(LocalDateTime.now());
        paymentMapper.update(payment);
    }

    private void markRefunded(SysPayment payment, String reason) {
        payment.setStatus(SysPayment.REFUNDED);
        payment.setRefundNo(generateNo("REF"));
        payment.setRefundTime(LocalDateTime.now());
        payment.setRefundReason(reason);
        payment.setUpdateTime(LocalDateTime.now());
        paymentMapper.update(payment);
    }

    private void refundWithAlipay(SysPayment payment, String reason) {
        alipayClient.refund(payment.getPaymentNo(), payment.getAmount(), generateNo("REF"), reason);
    }

    private void closeAlipayTradeIfNecessary(SysPayment payment) {
        if (!"ALIPAY".equals(payment.getChannel())) {
            return;
        }
        try {
            alipayClient.close(payment.getPaymentNo());
        } catch (IllegalStateException ignored) {
            // 支付宝订单不存在或已关闭时，本地订单仍可直接关闭。
        }
    }

    private SysPayment requireOwnedPayment(Long patientId, String paymentNo) {
        SysPayment payment = getOne(QueryWrapper.create().eq("payment_no", paymentNo));
        if (payment == null || !patientId.equals(payment.getPatientId())) {
            throw new IllegalArgumentException("支付订单不存在");
        }
        return payment;
    }

    private SysPayment getByRegistrationId(Long registrationId) {
        if (registrationId == null) {
            return null;
        }
        return getOne(QueryWrapper.create().eq("registration_id", registrationId));
    }

    private SysPayment getOne(QueryWrapper query) {
        List<SysPayment> payments = paymentMapper.selectListByQuery(query.limit(1));
        return payments.isEmpty() ? null : payments.get(0);
    }

    private void attachPaymentFields(RegistrationVO registration, SysPayment payment) {
        if (payment == null) {
            return;
        }
        registration.setPaymentNo(payment.getPaymentNo());
        registration.setPaymentStatus(payment.getStatus());
        registration.setPaymentChannel(payment.getChannel());
        registration.setPaymentTime(payment.getPayTime());
        registration.setRefundTime(payment.getRefundTime());
    }

    private Map<String, Object> paymentResult(SysPayment payment, String qrCode) {
        Map<String, Object> result = new HashMap<>();
        result.put("paymentNo", payment.getPaymentNo());
        result.put("status", payment.getStatus());
        result.put("channel", payment.getChannel());
        result.put("amount", payment.getAmount());
        result.put("qrCode", qrCode);
        return result;
    }

    private String generateNo(String prefix) {
        return prefix + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"))
                + ThreadLocalRandom.current().nextInt(1000, 9999);
    }
}
