package org.example.aispringboot.AiService;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.aispringboot.DTO.command.ConsultationSessionCreateDTO;
import org.example.aispringboot.common.ResultCode;
import org.example.aispringboot.entity.ConsultationMessage;
import org.example.aispringboot.entity.ConsultationSession;
import org.example.aispringboot.exception.BusinessException;
import org.example.aispringboot.service.ConsultationMessageService;
import org.example.aispringboot.service.ConsultationSessionService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 心理支持 AI 服务
 */
@Slf4j
@Service
public class PsychologicalSupportService {

    @Resource(name = "open-ai")
    private ChatClient chatClient;

    @Resource
    private ChatMemory chatMemory;

    @Resource
    private ConsultationSessionService consultationSessionService;

    @Resource
    private ConsultationMessageService consultationMessageService;

    /**
     * 开始咨询会话
     */
    public StructOutPut.StreamChatSession startSession(Long userId, ConsultationSessionCreateDTO createDTO) {
        // 创建数据库会话记录
        ConsultationSession consultationSession = consultationSessionService.createSession(userId, createDTO);
        if (consultationSession == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR.getCode(), "用户不存在，无法创建会话", null);
        }
        // 将初始用户消息保存到 Message 表
        consultationMessageService.saveUserMessage(
                consultationSession.getId(),
                createDTO.getInitialMessage(),
                createDTO.getEmotionTag());

        // 创建会话信息
        String sessionId = "session_" + consultationSession.getId();
        return new StructOutPut.StreamChatSession(
                sessionId,
                userId,
                createDTO.getInitialMessage(),
                System.currentTimeMillis(),
                System.currentTimeMillis() + 86400000L, // 24小时
                1,
                "ACTIVE"
        );
    }

    /**
     * 流式心理对话
     *
     * @param userId 当前登录用户，用于校验会话归属
     */
    public Flux<String> streamPsychologicalChat(String sessionId, String userMessage, Long userId) {
        // 创建响应流
        return Flux.create((FluxSink<String> sink) -> {
            // 解析参数中的会话ID
            Long dbSessionId = extractSessionId(sessionId);
            if (dbSessionId == null) {
                sink.error(new BusinessException(ResultCode.PARAM_ERROR.getCode(), "会话ID格式错误", null));
                return;
            }
            // 校验会话归属，防止向他人会话发送消息
            try {
                consultationSessionService.requireOwnedSession(dbSessionId, userId);
            } catch (BusinessException e) {
                sink.error(e);
                return;
            }

            // 是否为初始消息（startSession 已把初始消息写入数据库，避免重复保存）
            boolean isInitialMessage = false;
            List<ConsultationMessage> history = consultationMessageService.listRecentMessages(dbSessionId, 30);
            if (history.size() == 1) {
                ConsultationMessage only = history.get(0);
                if (only.getSenderType() != null && only.getSenderType() == 1
                        && userMessage.equals(only.getContent())) {
                    isInitialMessage = true;
                }
            }
            if (!isInitialMessage) {
                // 保存用户消息到数据库
                consultationMessageService.saveUserMessage(dbSessionId, userMessage, null);
            }

            // 每次请求都从数据库重建对话记忆：解决服务重启/刷新页面后历史会话上下文丢失、多实例不共享的问题。
            // 历史消息不包含当前这条用户消息（初始消息场景排除已入库的当前消息），当前消息由 MessageChatMemoryAdvisor 自动追加。
            String conversationId = "conversation_" + sessionId;
            chatMemory.clear(conversationId);
            int historyEnd = isInitialMessage ? history.size() - 1 : history.size();
            List<Message> historyMessages = new ArrayList<>();
            for (int i = 0; i < historyEnd; i++) {
                ConsultationMessage item = history.get(i);
                if (item.getContent() == null || item.getContent().isBlank()) {
                    continue;
                }
                if (item.getSenderType() != null && item.getSenderType() == 1) {
                    historyMessages.add(new UserMessage(item.getContent()));
                } else {
                    historyMessages.add(new AssistantMessage(item.getContent()));
                }
            }
            if (!historyMessages.isEmpty()) {
                chatMemory.add(conversationId, historyMessages);
            }

            // 构建系统提示词
            Prompt prompt = new Prompt(List.of(
                    new SystemMessage(PromptManage.PSYCHOLOGICAL_SUPPORT_SYSTEM_PROMPT)
            ));

            // 用于存储AI完成的响应
            StringBuilder fullResponse = new StringBuilder();
            AtomicReference<Disposable> subscriptionRef = new AtomicReference<>();
            sink.onCancel(() -> {
                Disposable subscription = subscriptionRef.get();
                if (subscription != null) {
                    subscription.dispose();
                }
            });

            // 使用chatClient发送消息到Open AI；publishOn 让流式回调与写库都在弹性线程池执行，避免阻塞 Reactor 线程
            subscriptionRef.set(chatClient.prompt(prompt)
                    .user(userMessage)
                    .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId))
                    .stream()
                    .content()
                    .publishOn(Schedulers.boundedElastic())
                    .subscribe(
                            fragment -> {
                                fullResponse.append(fragment);
                                sink.next(fragment);
                            },
                            error -> {
                                log.error("AI 流式对话失败，sessionId={}", dbSessionId, error);
                                // 已生成的部分回复仍然保存，避免用户已看到的内容丢失
                                if (!fullResponse.isEmpty()) {
                                    consultationMessageService.saveAIMessage(dbSessionId, fullResponse.toString(), "deepseek-chat");
                                }
                                sink.error(new BusinessException(ResultCode.SYSTEM_ERROR.getCode(),
                                        "AI服务暂时不可用，请稍后重试", null));
                            },
                            () -> {
                                String completeRes = fullResponse.toString();
                                // 将AI返回的内容保存到数据库
                                consultationMessageService.saveAIMessage(dbSessionId, completeRes, "deepseek-chat");
                                sink.complete();
                            }
                    ));
        });
    }

    /**
     * 获取参数中的 sessionId（从 "session_1" 这种格式中提取数据库主键）
     */
    public Long extractSessionId(String sessionId) {
        if (sessionId != null && sessionId.startsWith("session_")) {
            String idStr = sessionId.substring("session_".length());
            try {
                return Long.parseLong(idStr);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}
