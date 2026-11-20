package com.neuedu.test;

import com.mybatisflex.core.query.QueryWrapper;
import com.neuedu.entity.SysMenu;
import com.neuedu.entity.SysQueue;
import com.neuedu.entity.SysRegistration;
import com.neuedu.entity.SysRole;
import com.neuedu.entity.SysTriage;
import com.neuedu.entity.SysUser;
import com.neuedu.service.AuthService;
import com.neuedu.service.SysMenuService;
import com.neuedu.service.SysRegistrationService;
import com.neuedu.service.SysRoleService;
import com.neuedu.service.SysUserService;
import com.neuedu.service.impl.SysQueueServiceImpl;
import com.neuedu.service.impl.SysTriageServiceImpl;
import com.neuedu.vo.QueueVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HisExtendedServiceTest {
    @Mock
    private SysUserService sysUserService;
    @Mock
    private SysRoleService sysRoleService;
    @Mock
    private SysMenuService sysMenuService;
    @Mock
    private SysRegistrationService sysRegistrationService;
    @Mock
    private com.neuedu.service.SysPatientService sysPatientService;
    @Mock
    private com.neuedu.service.SysDeptService sysDeptService;
    @InjectMocks
    private AuthService authService;
    @Spy
    @InjectMocks
    private SysQueueServiceImpl sysQueueService;
    @Spy
    @InjectMocks
    private SysTriageServiceImpl sysTriageService;

    @Test
    void loginReturnsTokenAndRoleMenus() {
        SysUser user = SysUser.builder().id(1L).phone("13800000000").email("admin@medicloud.com")
                .password("encoded").roleId(2L).build();
        when(sysUserService.getOne(any(QueryWrapper.class))).thenReturn(user);
        when(sysRoleService.getById(2L)).thenReturn(SysRole.builder().id(2L).enabled(true).build());
        when(sysMenuService.listByRole(2L)).thenReturn(List.of(SysMenu.builder().id(3L).path("/dept").build()));

        Map<String, Object> result = authService.login("13800000000", "admin@medicloud.com");

        assertNotNull(result.get("token"));
        assertEquals(1, ((List<?>) result.get("menus")).size());
        assertEquals(1, authService.menus((String) result.get("token")).size());
    }

    @Test
    void loginRejectsUnknownPhoneAndEmail() {
        when(sysUserService.getOne(any(QueryWrapper.class))).thenReturn(null);

        assertNull(authService.login("13800000000", "unknown@medicloud.com"));
    }

    @Test
    void callIncrementsCountAndRecordsTime() {
        SysQueue queue = SysQueue.builder().id(1L).registrationId(2L).status("0").callCount(0).build();
        doReturn(queue).when(sysQueueService).getById(1L);
        when(sysRegistrationService.getById(2L)).thenReturn(SysRegistration.builder().id(2L).status("1").build());
        doReturn(true).when(sysQueueService).updateById(any(SysQueue.class));

        QueueVO result = sysQueueService.call(1L);

        assertEquals("1", result.getStatus());
        assertEquals(1, result.getCallCount());
        assertNotNull(result.getLastCallTime());
    }

    @Test
    void completeUpdatesRegistrationAndQueue() {
        SysQueue queue = SysQueue.builder().id(1L).registrationId(2L).build();
        doReturn(queue).when(sysQueueService).getById(1L);
        when(sysRegistrationService.updateStatus(2L, "2")).thenReturn(true);
        doReturn(true).when(sysQueueService).updateById(any(SysQueue.class));

        assertTrue(sysQueueService.complete(1L));
    }

    @Test
    void triageReusesExistingRecord() {
        when(sysRegistrationService.getById(2L)).thenReturn(SysRegistration.builder().id(2L).status("1").build());
        doReturn(SysTriage.builder().id(9L).registrationId(2L).build())
                .when(sysTriageService).getOne(any(QueryWrapper.class));
        doReturn(true).when(sysTriageService).saveOrUpdate(any(SysTriage.class));
        SysTriage triage = SysTriage.builder().registrationId(2L).priority("2").build();

        assertTrue(sysTriageService.saveTriage(triage));
        assertEquals(9L, triage.getId());
        assertNotNull(triage.getTriageTime());
    }
}
