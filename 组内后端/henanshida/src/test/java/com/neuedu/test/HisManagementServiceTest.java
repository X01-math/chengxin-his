package com.neuedu.test;

import com.neuedu.entity.SysPatient;
import com.neuedu.entity.SysRegistration;
import com.neuedu.entity.SysTitle;
import com.neuedu.entity.SysUser;
import com.neuedu.service.SysDeptService;
import com.neuedu.service.SysPatientService;
import com.neuedu.service.SysTitleService;
import com.neuedu.service.impl.SysRegistrationServiceImpl;
import com.neuedu.service.impl.SysUserServiceImpl;
import com.neuedu.vo.RegistrationVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HisManagementServiceTest {

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        org.springframework.test.util.ReflectionTestUtils.setField(
                sysRegistrationService, "sysUserService", sysUserService);
    }

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private SysPatientService sysPatientService;

    @Mock
    private SysDeptService sysDeptService;

    @Mock
    private SysTitleService sysTitleService;

    @Spy
    @InjectMocks
    private SysUserServiceImpl sysUserService;

    @Spy
    @InjectMocks
    private SysRegistrationServiceImpl sysRegistrationService;

    @Test
    void updateEncodesNewPassword() {
        doReturn(true).when(sysUserService).updateById(any(SysUser.class));
        when(passwordEncoder.encode("newPassword")).thenReturn("encodedPassword");
        SysUser user = SysUser.builder().id(1L).build();

        assertTrue(sysUserService.update(user, "newPassword"));
        assertEquals("encodedPassword", user.getPassword());
        assertNotNull(user.getPwdUpdateTime());
    }

    @Test
    void updateKeepsPasswordWhenBlank() {
        doReturn(true).when(sysUserService).updateById(any(SysUser.class));
        SysUser user = SysUser.builder().id(1L).password("oldPassword").build();

        assertTrue(sysUserService.update(user, " "));
        assertNull(user.getPassword());
        verify(passwordEncoder, never()).encode(any(String.class));
    }

    @Test
    void updateRegistrationRefreshesDoctorAndFeeSnapshot() {
        SysRegistration existing = SysRegistration.builder().id(1L).status("1").build();
        doReturn(existing).when(sysRegistrationService).getById(1L);
        SysUser doctor = SysUser.builder().id(2L).deptId(3L).titleId(4L).build();
        doReturn(doctor).when(sysUserService).getById(2L);
        when(sysTitleService.getById(4L)).thenReturn(SysTitle.builder().regFee(new BigDecimal("25.00")).build());
        doReturn(true).when(sysRegistrationService).updateById(any(SysRegistration.class));
        SysRegistration registration = SysRegistration.builder()
                .id(1L)
                .doctorId(2L)
                .patientId(99L)
                .regNo("DO-NOT-CHANGE")
                .status("3")
                .build();

        assertTrue(sysRegistrationService.updateRegistration(registration));
        assertEquals(3L, registration.getDeptId());
        assertEquals(4L, registration.getTitleId());
        assertEquals(new BigDecimal("25.00"), registration.getRegFee());
        assertNull(registration.getPatientId());
        assertNull(registration.getRegNo());
        assertNull(registration.getStatus());
    }

    @Test
    void updateRegistrationRejectsFinishedRecord() {
        SysRegistration existing = SysRegistration.builder().id(1L).status("2").build();
        doReturn(existing).when(sysRegistrationService).getById(1L);
        SysRegistration registration = SysRegistration.builder().id(1L).doctorId(2L).build();

        assertFalse(sysRegistrationService.updateRegistration(registration));
        verify(sysRegistrationService, never()).updateById(any(SysRegistration.class));
    }

    @Test
    void getDetailIncludesPatientAndDisplayNames() {
        SysRegistration record = SysRegistration.builder()
                .id(1L)
                .patientId(2L)
                .deptId(3L)
                .doctorId(4L)
                .titleId(5L)
                .build();
        doReturn(record).when(sysRegistrationService).getById(1L);
        when(sysPatientService.getById(2L)).thenReturn(SysPatient.builder().patientName("张三").build());
        when(sysDeptService.getById(3L)).thenReturn(com.neuedu.entity.SysDept.builder().deptName("内科").build());
        doReturn(SysUser.builder().realName("李医生").build()).when(sysUserService).getById(4L);
        when(sysTitleService.getById(5L)).thenReturn(SysTitle.builder().titleName("主任医师").build());

        RegistrationVO detail = sysRegistrationService.getDetailById(1L);

        assertEquals("张三", detail.getPatientName());
        assertEquals("内科", detail.getDeptName());
        assertEquals("李医生", detail.getDoctorName());
        assertEquals("主任医师", detail.getTitleName());
    }
}
