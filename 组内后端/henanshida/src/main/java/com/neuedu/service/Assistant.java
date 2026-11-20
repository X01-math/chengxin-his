package com.neuedu.service;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.Content;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.TokenStream;

import java.util.List;

/**
 * 平台 AI 助手（LangChain4j AI Service 接口，无实现类）
 */
public interface Assistant {
    /**
     * 带会话记忆的同步问答（管理端/通用场景）。
     * @param memoryId    会话记忆 key，决定上下文归属；不同 key 之间记忆完全隔离
     * @param userMessage 用户消息
     * @return 模型返回的完整回答文本
     */
    @SystemMessage("你是 MediCloud 智慧医疗管理平台的 AI 助手，主要协助处理门诊流程、科室管理、医护排班和挂号等管理问题。请用简体中文给出准确、清晰、简洁的回答；涉及疾病诊断或治疗时，提醒用户咨询专业医师，不要编造患者数据。")
    String chat(@MemoryId String memoryId, @dev.langchain4j.service.UserMessage String userMessage);

    /**
     * 带会话记忆的流式问答，返回增量 Token 流。
     * @param memoryId    会话记忆 key
     * @param userMessage 用户消息
     * @return 尚未启动的 Token 流，调用方负责 {@code start()} 与消费
     */
    @SystemMessage("你是 MediCloud 智慧医疗管理平台的 AI 助手。请用简体中文给出准确、清晰、简洁的回答；涉及疾病诊断或治疗时，提醒用户咨询专业医师，不要编造患者数据。")
    TokenStream chatStream(@MemoryId String memoryId, @dev.langchain4j.service.UserMessage String userMessage);

    /**
     * 无会话记忆的单轮问答。
     * @param userMessage 用户消息
     * @return 模型回答文本
     */
    String chat(String userMessage);

    /**
     * 无会话记忆的单轮问答（结构化消息入参，可携带多模态内容）。
     * @param userMessage 已构造好的用户消息（可含文本与图片等 {@code Content}）
     * @return 模型回答文本
     */
    String chat(UserMessage userMessage);

    /**
     * 无会话记忆的多轮问答，由调用方自行维护完整消息列表。
     * @param messages 完整对话消息列表（含历史），按顺序传给模型
     * @return 模型回答文本
     */
    String chat(List<ChatMessage> messages);
}
