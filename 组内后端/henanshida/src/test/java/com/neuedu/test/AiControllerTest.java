package com.neuedu.test;

import com.neuedu.controller.AiController;
import com.neuedu.service.Assistant;
import com.neuedu.service.AuthService;
import com.neuedu.vo.Result;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiControllerTest {
    @Mock
    Assistant assistant;
    @Mock
    AuthService authService;
    @InjectMocks
    AiController aiController;

    @Test
    void chatUsesAuthenticatedUserNamespaceAndReturnsAnswer() {
        when(authService.current("valid-token")).thenReturn(Map.of("user", Map.of()));
        when(assistant.chat(argThat(id -> id.startsWith("his-ai:") && id.endsWith(":session-1")), eq("你好")))
                .thenReturn("您好，有什么可以帮助您？");

        Result result = aiController.chat("  你好  ", "session-1", "valid-token");

        assertEquals(200, result.getCode());
        assertEquals("您好，有什么可以帮助您？", result.getContent());
    }

    @Test
    void chatRejectsInvalidLogin() {
        when(authService.current("expired-token")).thenReturn(null);

        Result result = aiController.chat("你好", "session-1", "expired-token");

        assertEquals(500, result.getCode());
        verify(assistant, never()).chat(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void chatRejectsBlankMessage() {
        when(authService.current("valid-token")).thenReturn(Map.of("user", Map.of()));

        Result result = aiController.chat("   ", "session-1", "valid-token");

        assertEquals(500, result.getCode());
        assertEquals("请输入要咨询的内容", result.getMessage());
        verify(assistant, never()).chat(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());
    }
}
