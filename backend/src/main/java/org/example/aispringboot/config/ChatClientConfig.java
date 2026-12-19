package org.example.aispringboot.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    /**
     * 共享的无状态 ChatClient。
     *
     * <p>会话记忆不能放在单例 ChatMemory 中：不同会话、同一会话的并发请求会互相切换/清空上下文。
     * 每次流式请求由 PsychologicalSupportService 从数据库读取最近消息并组装成独立的 Prompt。</p>
     */
    @Bean("open-ai")
    public ChatClient openAiChatClient(OpenAiChatModel openAiChatModel) {
        return ChatClient.builder(openAiChatModel).build();
    }
}
