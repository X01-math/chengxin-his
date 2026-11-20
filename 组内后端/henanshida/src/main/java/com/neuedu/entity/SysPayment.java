package com.neuedu.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("sys_payment")
public class SysPayment implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    public static final String UNPAID = "UNPAID";
    public static final String PAID = "PAID";
    public static final String REFUNDED = "REFUNDED";
    public static final String CLOSED = "CLOSED";

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String paymentNo;

    private Long registrationId;

    private Long patientId;

    private BigDecimal amount;

    private String channel;

    private String status;

    private String transactionNo;

    private LocalDateTime payTime;

    private String refundNo;

    private LocalDateTime refundTime;

    private String refundReason;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
