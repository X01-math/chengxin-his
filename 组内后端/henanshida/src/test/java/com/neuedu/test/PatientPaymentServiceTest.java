package com.neuedu.test;

import com.mybatisflex.core.query.QueryWrapper;
import com.neuedu.entity.SysPayment;
import com.neuedu.entity.SysRegistration;
import com.neuedu.mapper.SysPaymentMapper;
import com.neuedu.service.AlipayOpenApiClient;
import com.neuedu.service.PatientPaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientPaymentServiceTest {
    @Mock
    private SysPaymentMapper paymentMapper;
    @Mock
    private AlipayOpenApiClient alipayClient;
    private PatientPaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PatientPaymentService(paymentMapper, alipayClient);
    }

    @Test
    void createPaymentUsesRegistrationSnapshot() {
        when(paymentMapper.selectListByQuery(any(QueryWrapper.class))).thenReturn(List.of());
        SysRegistration registration = SysRegistration.builder().id(8L).patientId(3L)
                .regFee(new BigDecimal("25.50")).build();

        paymentService.create(registration);

        verify(paymentMapper).insert(any(SysPayment.class));
    }

    @Test
    void mockPayMarksUnpaidOrderAsPaid() {
        SysPayment payment = SysPayment.builder().id(1L).paymentNo("PAY1").patientId(3L)
                .status(SysPayment.UNPAID).build();
        when(paymentMapper.selectListByQuery(any(QueryWrapper.class))).thenReturn(List.of(payment));

        SysPayment result = paymentService.mockPay(3L, "PAY1");

        assertEquals(SysPayment.PAID, result.getStatus());
        verify(paymentMapper).update(payment);
    }

    @Test
    void paidOrderCanBeRefunded() {
        SysPayment payment = SysPayment.builder().id(1L).registrationId(8L).patientId(3L)
                .status(SysPayment.PAID).build();
        when(paymentMapper.selectListByQuery(any(QueryWrapper.class))).thenReturn(List.of(payment));

        paymentService.closeOrRefund(3L, 8L, "患者取消挂号");

        assertEquals(SysPayment.REFUNDED, payment.getStatus());
        verify(paymentMapper).update(payment);
    }

    @Test
    void cannotPayAnotherPatientsOrder() {
        SysPayment payment = SysPayment.builder().id(1L).paymentNo("PAY1").patientId(10L)
                .status(SysPayment.UNPAID).build();
        when(paymentMapper.selectListByQuery(any(QueryWrapper.class))).thenReturn(List.of(payment));

        assertThrows(IllegalArgumentException.class, () -> paymentService.mockPay(3L, "PAY1"));
        verify(paymentMapper, never()).update(any(SysPayment.class));
    }
}
