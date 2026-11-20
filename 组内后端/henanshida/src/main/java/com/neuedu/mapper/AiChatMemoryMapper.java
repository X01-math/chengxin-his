package com.neuedu.mapper;

import com.mybatisflex.core.BaseMapper;
import com.neuedu.entity.AiChatMemory;
import org.apache.ibatis.annotations.Delete;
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

    @Delete("DELETE FROM ai_chat_memory WHERE memory_id = #{memoryId}")
    int deleteByMemoryId(@Param("memoryId") String memoryId);
}
