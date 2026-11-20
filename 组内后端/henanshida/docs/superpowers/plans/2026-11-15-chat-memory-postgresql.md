# AI Chat Memory PostgreSQL Snapshot Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Mirror the existing Redis chat-memory snapshots into PostgreSQL while preserving Redis reads and best-effort chat behavior.

**Architecture:** Keep `RedisChatMemoryStore` as the single LangChain4j `ChatMemoryStore`. Add a MyBatis-Flex entity/mapper for `ai_chat_memory`; updates perform Redis first and PostgreSQL upsert second, deletes target both stores, and database failures are logged without escaping.

**Tech Stack:** Java 21, Spring Boot 3.5, LangChain4j 1.17, PostgreSQL JSONB, MyBatis-Flex, JUnit 5, Mockito, Maven.

**Version control:** The working directory is not a Git repository, so this plan contains no commit steps.

---

## File Structure

- Create `src/main/java/com/neuedu/entity/AiChatMemory.java`: maps one PostgreSQL snapshot row.
- Create `src/main/java/com/neuedu/mapper/AiChatMemoryMapper.java`: atomic upsert and deletion by `memory_id`.
- Modify `src/main/java/com/neuedu/chat/RedisChatMemoryStore.java`: coordinates Redis and PostgreSQL writes/deletes.
- Modify `src/main/resources/schema.sql`: creates the snapshot table during existing SQL initialization.
- Create `src/test/java/com/neuedu/chat/RedisChatMemoryStoreTest.java`: isolated unit tests with mocked Redis and Mapper.

### Task 1: Save the Same JSON Snapshot to Redis and PostgreSQL

**Files:**
- Create: `src/test/java/com/neuedu/chat/RedisChatMemoryStoreTest.java`
- Create: `src/main/java/com/neuedu/entity/AiChatMemory.java`
- Create: `src/main/java/com/neuedu/mapper/AiChatMemoryMapper.java`
- Modify: `src/main/resources/schema.sql`
- Modify: `src/main/java/com/neuedu/chat/RedisChatMemoryStore.java`

- [ ] **Step 1: Write the failing double-write test**

Create `RedisChatMemoryStoreTest.java`:

```java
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
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.List;

import static org.mockito.Mockito.verify;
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
}
```

- [ ] **Step 2: Run the test and confirm RED**

Run: `mvn -Dtest=RedisChatMemoryStoreTest test`

Expected: test compilation fails because `AiChatMemoryMapper` does not exist.

- [ ] **Step 3: Add the entity, Mapper, table, and minimal double-write call**

Create `AiChatMemory.java`:

```java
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
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("ai_chat_memory")
public class AiChatMemory implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id(keyType = KeyType.Auto)
    private Long id;
    private String memoryId;
    private String messagesJson;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
```

Create `AiChatMemoryMapper.java`:

```java
package com.neuedu.mapper;

import com.mybatisflex.core.BaseMapper;
import com.neuedu.entity.AiChatMemory;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

public interface AiChatMemoryMapper extends BaseMapper<AiChatMemory> {
    @Insert("""
            INSERT INTO ai_chat_memory (memory_id, messages_json, create_time, update_time)
            VALUES (#{memoryId}, CAST(#{messagesJson} AS jsonb), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            ON CONFLICT (memory_id) DO UPDATE
            SET messages_json = EXCLUDED.messages_json,
                update_time = CURRENT_TIMESTAMP
            """)
    int upsert(@Param("memoryId") String memoryId, @Param("messagesJson") String messagesJson);
}
```

Append to `schema.sql`:

```sql
CREATE TABLE IF NOT EXISTS ai_chat_memory (
    id BIGSERIAL PRIMARY KEY,
    memory_id TEXT NOT NULL UNIQUE,
    messages_json JSONB NOT NULL,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

In `RedisChatMemoryStore.java`, import `com.neuedu.mapper.AiChatMemoryMapper`, add this field beside `redisTemplate`, and add the upsert immediately after the Redis `set` call:

```java
@Resource
private AiChatMemoryMapper aiChatMemoryMapper;
```

```java
redisTemplate.opsForValue().set(id, message);
aiChatMemoryMapper.upsert(id, message);
```

- [ ] **Step 4: Run the test and confirm GREEN**

Run: `mvn -Dtest=RedisChatMemoryStoreTest test`

Expected: `Tests run: 1, Failures: 0, Errors: 0` and `BUILD SUCCESS`.

### Task 2: Delete the PostgreSQL Snapshot with the Redis Key

**Files:**
- Modify: `src/test/java/com/neuedu/chat/RedisChatMemoryStoreTest.java`
- Modify: `src/main/java/com/neuedu/mapper/AiChatMemoryMapper.java`
- Modify: `src/main/java/com/neuedu/chat/RedisChatMemoryStore.java`

- [ ] **Step 1: Add the failing delete test**

Add to `RedisChatMemoryStoreTest`:

```java
@Test
void deleteMessagesDeletesRedisAndPostgresSnapshots() {
    when(redisTemplate.hasKey(MEMORY_ID)).thenReturn(true);

    chatMemoryStore.deleteMessages(MEMORY_ID);

    verify(redisTemplate).delete(MEMORY_ID);
    verify(aiChatMemoryMapper).deleteByMemoryId(MEMORY_ID);
}
```

- [ ] **Step 2: Run the test and confirm RED**

Run: `mvn -Dtest=RedisChatMemoryStoreTest test`

Expected: test compilation fails because `deleteByMemoryId` does not exist.

- [ ] **Step 3: Implement database deletion**

Add the imports and method to `AiChatMemoryMapper`:

```java
import org.apache.ibatis.annotations.Delete;
```

```java
@Delete("DELETE FROM ai_chat_memory WHERE memory_id = #{memoryId}")
int deleteByMemoryId(@Param("memoryId") String memoryId);
```

Keep the existing Redis conditional deletion and add the database deletion after its `if` block in `deleteMessages`:

```java
if (redisTemplate.hasKey(id)) {
    redisTemplate.delete(id);
}
aiChatMemoryMapper.deleteByMemoryId(id);
```

- [ ] **Step 4: Run both tests and confirm GREEN**

Run: `mvn -Dtest=RedisChatMemoryStoreTest test`

Expected: `Tests run: 2, Failures: 0, Errors: 0` and `BUILD SUCCESS`.

### Task 3: Keep Database Failures from Interrupting Chat

**Files:**
- Modify: `src/test/java/com/neuedu/chat/RedisChatMemoryStoreTest.java`
- Modify: `src/main/java/com/neuedu/chat/RedisChatMemoryStore.java`

- [ ] **Step 1: Add failing exception-behavior tests**

Add these imports to the test:

```java
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.data.redis.RedisConnectionFailureException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
```

Add these tests:

```java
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
```

- [ ] **Step 2: Run the tests and confirm RED**

Run: `mvn -Dtest=RedisChatMemoryStoreTest test`

Expected: the two `IgnoresPostgresFailure` tests fail because `DataAccessResourceFailureException` currently escapes.

- [ ] **Step 3: Catch and log database failures**

Add Lombok `@Slf4j` to `RedisChatMemoryStore` and import `lombok.extern.slf4j.Slf4j` plus `org.springframework.dao.DataAccessException`.

Use these complete method bodies:

```java
@Override
public void updateMessages(Object memoryId, List<ChatMessage> messages) {
    String id = memoryId.toString();
    String message = ChatMessageSerializer.messagesToJson(messages);
    redisTemplate.opsForValue().set(id, message);
    try {
        aiChatMemoryMapper.upsert(id, message);
    } catch (DataAccessException e) {
        log.error("保存 AI 会话到 PostgreSQL 失败，memoryId={}", id, e);
    }
}
```

```java
@Override
public void deleteMessages(Object memoryId) {
    String id = memoryId.toString();
    if (redisTemplate.hasKey(id)) {
        redisTemplate.delete(id);
    }
    try {
        aiChatMemoryMapper.deleteByMemoryId(id);
    } catch (DataAccessException e) {
        log.error("删除 PostgreSQL 中的 AI 会话失败，memoryId={}", id, e);
    }
}
```

Update the class Javadoc to state that Redis remains the read/primary store and PostgreSQL stores a best-effort copy of the same truncated JSON snapshot.

- [ ] **Step 4: Run all store tests and confirm GREEN**

Run: `mvn -Dtest=RedisChatMemoryStoreTest test`

Expected: `Tests run: 5, Failures: 0, Errors: 0` and `BUILD SUCCESS`.

### Task 4: Regression Verification

**Files:**
- Verify all files listed above; no further production changes unless compilation exposes an incompatibility.

- [ ] **Step 1: Run focused and existing AI controller unit tests**

Run: `mvn -Dtest=RedisChatMemoryStoreTest,AiControllerTest test`

Expected: all 8 tests pass with `BUILD SUCCESS`.

- [ ] **Step 2: Compile the complete application**

Run: `mvn -DskipTests compile`

Expected: `BUILD SUCCESS` with the new entity and Mapper compiled by Java 21/MyBatis-Flex annotation processing.

- [ ] **Step 3: Report verification boundaries**

Report the exact passing commands. Do not claim a real PostgreSQL round trip was tested: these tests mock the Mapper, and no live database integration test is included in this focused change.
