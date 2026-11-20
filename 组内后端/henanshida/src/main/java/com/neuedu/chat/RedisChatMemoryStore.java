package com.neuedu.chat;

import com.neuedu.mapper.AiChatMemoryMapper;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 会话记忆的 Redis 实现：把某个 {@code memoryId} 对应的完整消息列表以 JSON 形式存取。
 *
 * <p>存储结构：key 就是 memoryId 原文（形如 his-ai:token哈希:sessionId），
 * value 是 LangChain4j 序列化后的消息数组 JSON（{@link ChatMessageSerializer} /
 * {@link ChatMessageDeserializer} 保证反序列化能还原出正确的消息类型）。</p>
 *
 * <p>为什么用 plain RedisTemplate 而不是 CacheManager：记忆需要"读-改-写"整体覆盖，
 * 且必须能读出原始 JSON 再交给框架反序列化，用缓存抽象会丢失消息类型信息。</p>
 *
 * <p>注意：当前写入未设置 TTL，会话 key 会一直驻留 Redis，长期运行需要定期清理或补上过期时间。</p>
 *
 * <p>Redis 仍是读取和主存储；PostgreSQL 通过 {@link AiChatMemoryMapper} 保存同一份
 * 截断后的 JSON 快照。数据库写入或删除失败仅记录错误日志，不阻断正常对话。</p>
 */
@Slf4j
@Component
public class RedisChatMemoryStore implements ChatMemoryStore {
    @Resource(name = "wyRedisTemplate")
    RedisTemplate<String, Object> redisTemplate;

    @Resource
    private AiChatMemoryMapper aiChatMemoryMapper;

    /**
     * 读取指定会话的全部历史消息。
     *
     * <p>key 不存在时返回空列表（而不是 null），符合 {@link ChatMemoryStore} 的约定：
     * 首次对话即"空历史 + 本次用户消息"。</p>
     *
     * @param memoryId 会话记忆 key（框架传入的 Object，实际类型为 String）
     * @return 历史消息列表，无记录时为空列表
     */
    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        String id = memoryId.toString();
        if (redisTemplate.hasKey(id)) {
            String messagesJson = redisTemplate.opsForValue().get(id).toString();
            List<ChatMessage> chatMessages = ChatMessageDeserializer.messagesFromJson(messagesJson);
            return chatMessages;
        }
        return List.of();
    }

    /**
     * 覆盖写入指定会话的全部消息（框架每次追加消息后都会整体回写）。
     *
     * @param memoryId 会话记忆 key
     * @param messages 当前窗口内的完整消息列表（已由 MessageWindowChatMemory 截断）
     */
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

    /**
     * 删除指定会话的记忆（可用于"清空对话"或用户登出时清理）。
     *
     * @param memoryId 会话记忆 key
     */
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
}
