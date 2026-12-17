package org.example.aispringboot.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.example.aispringboot.DTO.command.ConsultationSessionCreateDTO;
import org.example.aispringboot.common.ResultCode;
import org.example.aispringboot.entity.ConsultationMessage;
import org.example.aispringboot.entity.ConsultationSession;
import org.example.aispringboot.entity.User;
import org.example.aispringboot.exception.BusinessException;
import org.example.aispringboot.mapper.ConsultationMessageMapper;
import org.example.aispringboot.mapper.ConsultationSessionMapper;
import org.example.aispringboot.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 咨询会话服务
 */
@Service
public class ConsultationSessionService {

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private UserMapper userMapper;

    @Resource
    private ConsultationSessionMapper consultationSessionMapper;

    @Resource
    private ConsultationMessageMapper consultationMessageMapper;

    /**
     * 创建咨询会话
     */
    public ConsultationSession createSession(Long userId, ConsultationSessionCreateDTO createDTO) {
        // 验证用户是否存在
        User user = userMapper.selectById(userId);
        if (user != null) {
            // 创建会话记录
            ConsultationSession session = ConsultationSession.builder()
                    .userId(userId)
                    .sessionTitle(createDTO.getSessionTitle())
                    .startedAt(LocalDateTime.now())
                    .build();
            // 如果未提供标题，自动生成默认标题
            if (StrUtil.isBlank(createDTO.getSessionTitle())) {
                session.setSessionTitle("情绪AI助手 - " + DateUtil.format(LocalDateTime.now(), "yyyy-MM-dd HH:mm"));
            }
            // 插入记录
            consultationSessionMapper.insert(session);
            return session;
        }
        return null;
    }

    /**
     * 前台：当前用户的会话分页列表
     */
    public Map<String, Object> frontPage(Long userId, int pageNum, int pageSize) {
        LambdaQueryWrapper<ConsultationSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ConsultationSession::getUserId, userId)
                .orderByDesc(ConsultationSession::getStartedAt)
                .orderByDesc(ConsultationSession::getId);

        Long total = consultationSessionMapper.selectCount(wrapper);
        wrapper.last("LIMIT " + (pageNum - 1) * pageSize + ", " + pageSize);
        List<ConsultationSession> sessions = consultationSessionMapper.selectList(wrapper);

        List<Map<String, Object>> records = new ArrayList<>();
        for (ConsultationSession session : sessions) {
            List<ConsultationMessage> messages = listMessages(session.getId());
            ConsultationMessage last = messages.isEmpty() ? null : messages.get(messages.size() - 1);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", session.getId());
            row.put("sessionTitle", session.getSessionTitle());
            row.put("createAt", format(session.getStartedAt()));
            row.put("lastMessage", last == null ? "" : last.getContent());
            row.put("messageCount", messages.size());
            long minutes = 0;
            if (last != null && last.getCreatedAt() != null && session.getStartedAt() != null) {
                minutes = Math.max(0, Duration.between(session.getStartedAt(), last.getCreatedAt()).toMinutes());
            }
            row.put("duration", minutes);
            records.add(row);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        return result;
    }

    /**
     * 后台：全部会话分页列表
     */
    public Map<String, Object> adminPage(int currentPage, int pageSize) {
        LambdaQueryWrapper<ConsultationSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ConsultationSession::getStartedAt)
                .orderByDesc(ConsultationSession::getId);

        Long total = consultationSessionMapper.selectCount(wrapper);
        wrapper.last("LIMIT " + (currentPage - 1) * pageSize + ", " + pageSize);
        List<ConsultationSession> sessions = consultationSessionMapper.selectList(wrapper);

        List<Map<String, Object>> records = new ArrayList<>();
        for (ConsultationSession session : sessions) {
            List<ConsultationMessage> messages = listMessages(session.getId());
            ConsultationMessage last = messages.isEmpty() ? null : messages.get(messages.size() - 1);
            User user = session.getUserId() == null ? null : userMapper.selectById(session.getUserId());
            String nickname = "未知用户";
            String avatar = null;
            if (user != null) {
                nickname = StrUtil.isNotBlank(user.getNickname()) ? user.getNickname() : user.getUsername();
                avatar = user.getAvatar();
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", session.getId());
            row.put("userNickname", nickname);
            row.put("userAvatar", avatar);
            row.put("sessionTitle", session.getSessionTitle());
            row.put("lastMessageContent", last == null ? "" : last.getContent());
            row.put("messageCount", messages.size());
            row.put("createdAt", format(session.getStartedAt()));
            row.put("lastMessageTime", format(last != null && last.getCreatedAt() != null
                    ? last.getCreatedAt() : session.getStartedAt()));
            records.add(row);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("currentPage", currentPage);
        result.put("pageSize", pageSize);
        return result;
    }

    /**
     * 会话消息列表（同时提供 createAt 和 createdAt，兼容前台/后台字段名）
     */
    public List<Map<String, Object>> getMessages(Long sessionId) {
        List<ConsultationMessage> messages = listMessages(sessionId);
        List<Map<String, Object>> list = new ArrayList<>();
        for (ConsultationMessage message : messages) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", message.getId());
            row.put("sessionId", message.getSessionId());
            row.put("senderType", message.getSenderType());
            row.put("messageType", message.getMessageType());
            row.put("content", message.getContent());
            row.put("emotionTag", message.getEmotionTag());
            row.put("createAt", format(message.getCreatedAt()));
            row.put("createdAt", format(message.getCreatedAt()));
            list.add(row);
        }
        return list;
    }

    /**
     * 前台：会话消息详情（校验会话归属，防止越权查看他人会话）
     */
    public List<Map<String, Object>> getOwnedMessages(Long sessionId, Long userId) {
        requireOwnedSession(sessionId, userId);
        return getMessages(sessionId);
    }

    /**
     * 校验会话存在且属于指定用户，否则抛出无权限异常
     */
    public ConsultationSession requireOwnedSession(Long sessionId, Long userId) {
        ConsultationSession session = sessionId == null ? null : consultationSessionMapper.selectById(sessionId);
        if (session == null || userId == null || !userId.equals(session.getUserId())) {
            throw new BusinessException(ResultCode.AUTHORIZED_ERROR.getCode(), "无权操作该会话", null);
        }
        return session;
    }

    /**
     * 前台：删除会话及其消息（校验归属）
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteSession(Long sessionId, Long userId) {
        requireOwnedSession(sessionId, userId);
        LambdaQueryWrapper<ConsultationMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ConsultationMessage::getSessionId, sessionId);
        consultationMessageMapper.delete(wrapper);
        consultationSessionMapper.deleteById(sessionId);
    }

    private List<ConsultationMessage> listMessages(Long sessionId) {
        LambdaQueryWrapper<ConsultationMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ConsultationMessage::getSessionId, sessionId)
                .orderByAsc(ConsultationMessage::getCreatedAt)
                .orderByAsc(ConsultationMessage::getId);
        return consultationMessageMapper.selectList(wrapper);
    }

    private String format(LocalDateTime time) {
        return time == null ? null : time.format(DTF);
    }
}
