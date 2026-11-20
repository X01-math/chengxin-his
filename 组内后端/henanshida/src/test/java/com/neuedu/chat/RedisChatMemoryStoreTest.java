package com.neuedu.chat;

import com.neuedu.mapper.AiChatMemoryMapper;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.data.message.UserMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RedisChatMemoryStoreTest {
    private static final String MEMORY_ID = "his-ai:user-hash:session-1";

    @Mock
    private RedisTemplate<String, Object> redisTemplate;
    @Mock
    private ValueOperations<String, Object> valueOperations;
    @Mock
    private AiChatMemoryMapper aiChatMemoryMapper;
    @InjectMocks
    private RedisChatMemoryStore chatMemoryStore;

    @Test
    void updateMessagesWritesSameSnapshotToRedisAndPostgres() {
        List<ChatMessage> messages = List.of(UserMessage.from("你好"));
        String json = ChatMessageSerializer.messagesToJson(messages);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        chatMemoryStore.updateMessages(MEMORY_ID, messages);

        verify(valueOperations).set(MEMORY_ID, json);
        verify(aiChatMemoryMapper).upsert(MEMORY_ID, json);
    }

    @Test
    void deleteMessagesDeletesRedisAndPostgresSnapshots() {
        when(redisTemplate.hasKey(MEMORY_ID)).thenReturn(true);

        chatMemoryStore.deleteMessages(MEMORY_ID);

        verify(redisTemplate).delete(MEMORY_ID);
        verify(aiChatMemoryMapper).deleteByMemoryId(MEMORY_ID);
    }

    @Test
    void updateMessagesIgnoresPostgresFailureAfterRedisSave() {
        List<ChatMessage> messages = List.of(UserMessage.from("你好"));
        String json = ChatMessageSerializer.messagesToJson(messages);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        doThrow(new DataAccessResourceFailureException("database unavailable"))
                .when(aiChatMemoryMapper).upsert(MEMORY_ID, json);

        assertDoesNotThrow(() -> chatMemoryStore.updateMessages(MEMORY_ID, messages));

        verify(valueOperations).set(MEMORY_ID, json);
    }

    @Test
    void updateMessagesDoesNotWritePostgresWhenRedisFails() {
        List<ChatMessage> messages = List.of(UserMessage.from("你好"));
        String json = ChatMessageSerializer.messagesToJson(messages);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        doThrow(new RedisConnectionFailureException("Redis unavailable"))
                .when(valueOperations).set(MEMORY_ID, json);

        assertThrows(RedisConnectionFailureException.class,
                () -> chatMemoryStore.updateMessages(MEMORY_ID, messages));

        verifyNoInteractions(aiChatMemoryMapper);
    }

    @Test
    void deleteMessagesIgnoresPostgresFailureAfterRedisDelete() {
        when(redisTemplate.hasKey(MEMORY_ID)).thenReturn(true);
        doThrow(new DataAccessResourceFailureException("database unavailable"))
                .when(aiChatMemoryMapper).deleteByMemoryId(MEMORY_ID);

        assertDoesNotThrow(() -> chatMemoryStore.deleteMessages(MEMORY_ID));

        verify(redisTemplate).delete(MEMORY_ID);
    }
}
