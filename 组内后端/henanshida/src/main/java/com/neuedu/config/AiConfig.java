package com.neuedu.config;

import com.neuedu.service.Assistant;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 组装Ai能力 主要做：
 * （1）创建流式模型 封装StreamingChatModel
 * （2）创建Assistant
 */
@Configuration
public class AiConfig {
    /**
     * 构建流式对话模型（OpenAI 兼容协议，实际指向 Moonshot/Kimi）。
     * @param apiKey    模型服务密钥
     * @param baseUrl   服务地址（OpenAI 兼容端点，如 {@code https://api.moonshot.cn/v1}）
     * @param modelName 模型名称
     * @return 流式模型实例
     */
    @Bean
    StreamingChatModel streamingChatModel(
            @org.springframework.beans.factory.annotation.Value("${langchain4j.open-ai.chat-model.api-key}") String apiKey,
            @org.springframework.beans.factory.annotation.Value("${langchain4j.open-ai.chat-model.base-url}") String baseUrl,
            @org.springframework.beans.factory.annotation.Value("${langchain4j.open-ai.chat-model.model-name}") String modelName) {
        return dev.langchain4j.model.openai.OpenAiStreamingChatModel.builder()
                .apiKey(apiKey).baseUrl(baseUrl).modelName(modelName).build();
    }

    /**
     * 组装 AI 助手代理：同步模型 + 流式模型 + 带持久化的会话记忆。
     * @param chatModel          同步对话模型（starter 自动装配）
     * @param streamingChatModel 流式对话模型
     * @param chatMemoryStore    记忆存储实现（Redis）
     * @return 可直接注入 Controller/Service 的 {@link Assistant} 代理对象
     */
    @Bean
    Assistant assistant(ChatModel chatModel, StreamingChatModel streamingChatModel, ChatMemoryStore chatMemoryStore) {
        return AiServices.builder(Assistant.class)
                .chatModel(chatModel)
                .streamingChatModel(streamingChatModel)
                .chatMemoryProvider(memoryId -> MessageWindowChatMemory.builder()
                        .id(memoryId)
                        .maxMessages(20)
                        .chatMemoryStore(chatMemoryStore)
                        .build())
                .build();
    }
}
