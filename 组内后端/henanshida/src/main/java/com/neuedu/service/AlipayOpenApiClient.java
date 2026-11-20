package com.neuedu.service;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.HtmlUtils;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * 支付宝 OpenAPI 轻量客户端：只依赖 Spring/JDK，完成 RSA2 签名、接口调用和异步通知验签。
 *
 * <p>官方 SDK 体积较大；这里实现当面付预下单、订单查询、交易关闭和退款所需的最小 OpenAPI 调用。</p>
 */
@Component
public class AlipayOpenApiClient {
    private final ObjectMapper objectMapper;
    private final ObjectMapper alipayMapper = new ObjectMapper().configure(JsonGenerator.Feature.ESCAPE_NON_ASCII, true);
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${alipay.gateway:https://openapi.alipay.com/gateway.do}")
    private String gateway;
    @Value("${alipay.app-id:}")
    private String appId;
    @Value("${alipay.merchant-private-key:}")
    private String merchantPrivateKey;
    @Value("${alipay.alipay-public-key:}")
    private String alipayPublicKey;
    @Value("${alipay.notify-url:}")
    private String notifyUrl;

    public AlipayOpenApiClient(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public boolean configured() {
        return StringUtils.hasText(appId) && StringUtils.hasText(merchantPrivateKey) && StringUtils.hasText(alipayPublicKey);
    }

    public Map<String, Object> precreate(String paymentNo, BigDecimal amount) {
        Map<String, Object> biz = new HashMap<>();
        biz.put("out_trade_no", paymentNo);
        biz.put("total_amount", amount.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString());
        biz.put("subject", "Registration Fee");
        return execute("alipay.trade.precreate", biz, true);
    }

    public String pagePay(String paymentNo, BigDecimal amount, String returnUrl) {
        ensureConfigured();
        try {
            Map<String, Object> biz = new HashMap<>();
            biz.put("out_trade_no", paymentNo);
            biz.put("total_amount", amount.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString());
            biz.put("subject", "Registration Fee");
            biz.put("product_code", "FAST_INSTANT_TRADE_PAY");

            Map<String, String> params = new HashMap<>();
            params.put("app_id", appId);
            params.put("method", "alipay.trade.page.pay");
            params.put("charset", "UTF-8");
            params.put("sign_type", "RSA2");
            params.put("version", "1.0");
            params.put("format", "json");
            params.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            params.put("biz_content", alipayMapper.writeValueAsString(biz));
            if (StringUtils.hasText(notifyUrl)) {
                params.put("notify_url", notifyUrl);
            }
            if (StringUtils.hasText(returnUrl)) {
                params.put("return_url", returnUrl);
            }
            params.put("sign", rsaSign(getSignContent(params, false)));

            String requestUrl = gateway + (gateway.contains("?") ? "&" : "?") + "charset=" + urlEncode(params.get("charset"));
            StringBuilder html = new StringBuilder();
            html.append("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>支付宝支付</title></head><body>");
            html.append("<form id='alipay_submit' name='alipay_submit' accept-charset='UTF-8' action='")
                    .append(HtmlUtils.htmlEscape(requestUrl)).append("' method='POST'>");
            params.forEach((key, value) -> {
                if (!"charset".equals(key)) {
                    html.append("<input type='hidden' name='").append(HtmlUtils.htmlEscape(key))
                            .append("' value='").append(HtmlUtils.htmlEscape(value)).append("'/>");
                }
            });
            html.append("</form><script>document.forms['alipay_submit'].submit();</script></body></html>");
            return html.toString();
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("支付宝网页支付创建失败：" + e.getMessage(), e);
        }
    }

    public Map<String, Object> query(String paymentNo) {
        Map<String, Object> biz = Map.of("out_trade_no", paymentNo);
        return execute("alipay.trade.query", biz, false, true);
    }

    public Map<String, Object> refund(String paymentNo, BigDecimal amount, String refundNo, String reason) {
        Map<String, Object> biz = new HashMap<>();
        biz.put("out_trade_no", paymentNo);
        biz.put("refund_amount", amount.stripTrailingZeros().toPlainString());
        biz.put("out_request_no", refundNo);
        biz.put("refund_reason", reason);
        return execute("alipay.trade.refund", biz, false);
    }

    public void close(String paymentNo) {
        Map<String, Object> biz = Map.of("out_trade_no", paymentNo);
        execute("alipay.trade.close", biz, false);
    }

    public boolean verifyNotify(Map<String, String> params) {
        if (!configured()) {
            return false;
        }
        try {
            String sign = params.get("sign");
            if (!StringUtils.hasText(sign)) {
                return false;
            }
            String content = getSignContent(params, true);
            Signature verifier = Signature.getInstance("SHA256withRSA");
            verifier.initVerify(parsePublicKey(alipayPublicKey));
            verifier.update(content.getBytes(StandardCharsets.UTF_8));
            return verifier.verify(Base64.getDecoder().decode(sign));
        } catch (Exception e) {
            return false;
        }
    }

    private Map<String, Object> execute(String method, Map<String, Object> bizContent, boolean attachNotifyUrl) {
        return execute(method, bizContent, attachNotifyUrl, false);
    }

    private Map<String, Object> execute(String method, Map<String, Object> bizContent, boolean attachNotifyUrl, boolean allowTradeNotExist) {
        ensureConfigured();
        try {
            Map<String, String> params = new HashMap<>();
            params.put("app_id", appId);
            params.put("method", method);
            params.put("charset", "UTF-8");
            params.put("sign_type", "RSA2");
            params.put("version", "1.0");
            params.put("format", "json");
            params.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            params.put("biz_content", alipayMapper.writeValueAsString(bizContent));
            if (attachNotifyUrl && StringUtils.hasText(notifyUrl)) {
                params.put("notify_url", notifyUrl);
            }
            params.put("sign", rsaSign(getSignContent(params, false)));

            String charset = params.get("charset");
            String requestUrl = gateway + (gateway.contains("?") ? "&" : "?") + "charset=" + urlEncode(charset);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(new MediaType(MediaType.APPLICATION_FORM_URLENCODED, StandardCharsets.UTF_8));
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            params.forEach((key, value) -> {
                if (!"charset".equals(key)) {
                    body.add(key, value);
                }
            });
            ResponseEntity<String> response = restTemplate.postForEntity(requestUrl, new HttpEntity<>(body, headers), String.class);

            JsonNode root = objectMapper.readTree(response.getBody());
            String responseKey = method.replace('.', '_') + "_response";
            JsonNode node = root == null ? null : root.get(responseKey);
            if (node == null) {
                throw new IllegalStateException("支付宝接口响应格式异常");
            }
            Map<String, Object> result = objectMapper.convertValue(node, Map.class);
            String code = String.valueOf(result.get("code"));
            boolean missingTrade = allowTradeNotExist && "40004".equals(code) && "ACQ.TRADE_NOT_EXIST".equals(result.get("sub_code"));
            if (!"10000".equals(code) && !missingTrade) {
                throw new IllegalStateException("支付宝接口调用失败：code=" + code
                        + ", sub_code=" + result.get("sub_code")
                        + ", sub_msg=" + result.get("sub_msg"));
            }
            return result;
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("支付宝接口调用失败，请稍后重试", e);
        }
    }

    private void ensureConfigured() {
        if (!configured()) {
            throw new IllegalStateException("支付宝支付未配置，请先设置 ALIPAY_APP_ID、ALIPAY_PRIVATE_KEY、ALIPAY_PUBLIC_KEY、ALIPAY_NOTIFY_URL");
        }
    }

    private String getSignContent(Map<String, ? extends CharSequence> params, boolean excludeSignType) {
        Map<String, String> sorted = new TreeMap<>();
        params.forEach((key, value) -> {
            if (key.equals("sign") || value == null || (excludeSignType && key.equals("sign_type"))) {
                return;
            }
            sorted.put(key, value.toString());
        });
        StringBuilder content = new StringBuilder();
        sorted.forEach((key, value) -> {
            if (content.length() > 0) {
                content.append('&');
            }
            content.append(key).append('=').append(value);
        });
        return content.toString();
    }

    private String rsaSign(String content) throws Exception {
        Signature signer = Signature.getInstance("SHA256withRSA");
        signer.initSign(parsePrivateKey(merchantPrivateKey));
        signer.update(content.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(signer.sign());
    }

    private PrivateKey parsePrivateKey(String key) throws Exception {
        String clean = key.replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        byte[] decoded = Base64.getDecoder().decode(clean);
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(decoded));
    }

    private PublicKey parsePublicKey(String key) throws Exception {
        String clean = key.replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");
        byte[] decoded = Base64.getDecoder().decode(clean);
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(decoded));
    }

    private String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8)
                .replace("+", "%20")
                .replace("*", "%2A")
                .replace("%7E", "~");
    }
}
