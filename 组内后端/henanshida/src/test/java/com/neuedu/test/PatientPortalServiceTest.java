package com.neuedu.test;

import com.mybatisflex.core.query.QueryWrapper;
import com.neuedu.entity.SysPatient;
import com.neuedu.entity.SysRegistration;
import com.neuedu.entity.SysSchedule;
import com.neuedu.entity.SysUser;
import com.neuedu.mapper.SysScheduleMapper;
import com.neuedu.service.SysDeptService;
import com.neuedu.service.SysPatientService;
import com.neuedu.service.SysRegistrationService;
import com.neuedu.service.SysScheduleService;
import com.neuedu.service.SysTitleService;
import com.neuedu.service.SysUserService;
import com.neuedu.service.PatientPaymentService;
import com.neuedu.service.PatientPortalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientPortalServiceTest {
    @Mock private SysDeptService deptService;
    @Mock private SysUserService userService;
    @Mock private SysPatientService patientService;
    @Mock private SysTitleService titleService;
    @Mock private SysScheduleService scheduleService;
    @Mock private SysRegistrationService registrationService;
    @Mock private SysScheduleMapper scheduleMapper;
    @Mock private PatientPaymentService paymentService;
    private PatientPortalService portalService;

    @BeforeEach
    void setUp() {
        portalService = new PatientPortalService(deptService, userService, patientService, titleService,
                scheduleService, registrationService, scheduleMapper, paymentService);
    }

    @Test
    void bookingChecksOwnershipAndConsumesQuota() {
        SysSchedule schedule = SysSchedule.builder().id(5L).doctorId(8L).deptId(2L)
                .workDate(LocalDate.now().plusDays(1)).period("1").quota(10).bookedCount(2).enabled(true).build();
        when(scheduleService.getById(5L)).thenReturn(schedule);
        when(userService.getById(8L)).thenReturn(SysUser.builder().id(8L).enabled(true).build());
        when(registrationService.count(any(QueryWrapper.class))).thenReturn(0L);
        when(scheduleMapper.incrementBooked(5L)).thenReturn(1);
        when(patientService.getById(3L)).thenReturn(SysPatient.builder().id(3L).patientName("患者").build());
        when(registrationService.add(any(SysRegistration.class), any(SysPatient.class))).thenReturn(true);

        portalService.book(3L, 5L);

        verify(scheduleMapper).incrementBooked(5L);
        verify(registrationService).add(any(SysRegistration.class), any(SysPatient.class));
        verify(paymentService).create(any(SysRegistration.class));
    }

    @Test
    void fullScheduleDoesNotCreateRegistration() {
        when(scheduleService.getById(5L)).thenReturn(SysSchedule.builder().id(5L).doctorId(8L)
                .workDate(LocalDate.now().plusDays(1)).period("1").enabled(true).build());
        when(userService.getById(8L)).thenReturn(SysUser.builder().id(8L).enabled(true).build());
        when(registrationService.count(any(QueryWrapper.class))).thenReturn(0L);
        when(scheduleMapper.incrementBooked(5L)).thenReturn(0);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> portalService.book(3L, 5L));

        assertEquals("该时段号源已满，请选择其他时间", error.getMessage());
        verify(registrationService, never()).add(any(), any());
    }

    @Test
    void cannotCancelAnotherPatientsRegistration() {
        when(registrationService.getById(9L)).thenReturn(SysRegistration.builder().id(9L).patientId(10L).status("1").build());

        assertThrows(IllegalArgumentException.class, () -> portalService.cancel(3L, 9L));
        verify(registrationService, never()).updateStatus(any(), any());
    }
}
