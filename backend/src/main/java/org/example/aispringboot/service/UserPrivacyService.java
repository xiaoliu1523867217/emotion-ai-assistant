package org.example.aispringboot.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.example.aispringboot.common.ResultCode;
import org.example.aispringboot.entity.ConsultationMessage;
import org.example.aispringboot.entity.ConsultationSession;
import org.example.aispringboot.entity.EmotionDiary;
import org.example.aispringboot.entity.User;
import org.example.aispringboot.exception.BusinessException;
import org.example.aispringboot.mapper.ConsultationMessageMapper;
import org.example.aispringboot.mapper.ConsultationSessionMapper;
import org.example.aispringboot.mapper.EmotionDiaryMapper;
import org.example.aispringboot.mapper.UserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户隐私权利：导出我的全部数据、注销账号。
 */
@Service
public class UserPrivacyService {

    /** 与前端隐私说明页展示的版本保持一致；政策有实质变化时递增 */
    public static final String PRIVACY_POLICY_VERSION = "2026-12-19";

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private UserMapper userMapper;
    @Resource
    private EmotionDiaryMapper emotionDiaryMapper;
    @Resource
    private ConsultationSessionMapper consultationSessionMapper;
    @Resource
    private ConsultationMessageMapper consultationMessageMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 导出当前用户的账号资料、全部情绪日记、全部会话与消息。
     * 不包含密码哈希、JWT 或其他用户的数据。
     */
    public Map<String, Object> exportMyData(Long userId) {
        User user = requireUser(userId);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("formatVersion", "1.0");
        result.put("exportedAt", LocalDateTime.now().format(DTF));
        result.put("privacyPolicyVersion", PRIVACY_POLICY_VERSION);

        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("id", user.getId());
        profile.put("username", user.getUsername());
        profile.put("email", user.getEmail());
        profile.put("nickname", user.getNickname());
        profile.put("phone", user.getPhone());
        profile.put("avatar", user.getAvatar());
        profile.put("gender", user.getGender());
        profile.put("birthday", user.getBirthday() == null ? null : user.getBirthday().toString());
        profile.put("userType", user.getUserType());
        profile.put("status", user.getStatus());
        profile.put("privacyConsentVersion", user.getPrivacyConsentVersion());
        profile.put("privacyConsentAt", format(user.getPrivacyConsentAt()));
        profile.put("createdAt", format(user.getCreatedAt()));
        profile.put("updatedAt", format(user.getUpdatedAt()));
        result.put("profile", profile);

        LambdaQueryWrapper<EmotionDiary> diaryWrapper = new LambdaQueryWrapper<>();
        diaryWrapper.eq(EmotionDiary::getUserId, userId)
                .orderByAsc(EmotionDiary::getDiaryDate)
                .orderByAsc(EmotionDiary::getId);
        List<Map<String, Object>> diaries = new ArrayList<>();
        for (EmotionDiary diary : emotionDiaryMapper.selectList(diaryWrapper)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", diary.getId());
            row.put("diaryDate", diary.getDiaryDate() == null ? null : diary.getDiaryDate().toString());
            row.put("moodScore", diary.getMoodScore());
            row.put("dominantEmotion", diary.getDominantEmotion());
            row.put("emotionTriggers", diary.getEmotionTriggers());
            row.put("diaryContent", diary.getDiaryContent());
            row.put("sleepQuality", diary.getSleepQuality());
            row.put("stressLevel", diary.getStressLevel());
            row.put("aiEmotionAnalysis", diary.getAiEmotionAnalysis());
            row.put("aiAnalysisUpdatedAt", format(diary.getAiAnalysisUpdatedAt()));
            row.put("createdAt", format(diary.getCreatedAt()));
            row.put("updatedAt", format(diary.getUpdatedAt()));
            diaries.add(row);
        }
        result.put("emotionDiaries", diaries);

        LambdaQueryWrapper<ConsultationSession> sessionWrapper = new LambdaQueryWrapper<>();
        sessionWrapper.eq(ConsultationSession::getUserId, userId)
                .orderByAsc(ConsultationSession::getStartedAt)
                .orderByAsc(ConsultationSession::getId);
        List<Map<String, Object>> sessions = new ArrayList<>();
        for (ConsultationSession session : consultationSessionMapper.selectList(sessionWrapper)) {
            Map<String, Object> sessionRow = new LinkedHashMap<>();
            sessionRow.put("id", session.getId());
            sessionRow.put("sessionTitle", session.getSessionTitle());
            sessionRow.put("startedAt", format(session.getStartedAt()));
            sessionRow.put("lastEmotionAnalysis", session.getLastEmotionAnalysis());
            sessionRow.put("lastEmotionUpdatedAt", format(session.getLastEmotionUpdatedAt()));

            LambdaQueryWrapper<ConsultationMessage> messageWrapper = new LambdaQueryWrapper<>();
            messageWrapper.eq(ConsultationMessage::getSessionId, session.getId())
                    .orderByAsc(ConsultationMessage::getCreatedAt)
                    .orderByAsc(ConsultationMessage::getId);
            List<Map<String, Object>> messages = new ArrayList<>();
            for (ConsultationMessage message : consultationMessageMapper.selectList(messageWrapper)) {
                Map<String, Object> messageRow = new LinkedHashMap<>();
                messageRow.put("id", message.getId());
                messageRow.put("senderType", message.getSenderType());
                messageRow.put("messageType", message.getMessageType());
                messageRow.put("content", message.getContent());
                messageRow.put("emotionTag", message.getEmotionTag());
                messageRow.put("aiModel", message.getAiModel());
                messageRow.put("createdAt", format(message.getCreatedAt()));
                messages.add(messageRow);
            }
            sessionRow.put("messages", messages);
            sessions.add(sessionRow);
        }
        result.put("consultationSessions", sessions);
        return result;
    }

    /**
     * 注销当前账号。数据库外键会级联删除日记、会话及消息；管理员文章的作者会被置空。
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteMyAccount(Long userId, String password, String confirmText) {
        User user = requireUser(userId);
        if (!"注销账号".equals(StrUtil.trim(confirmText))) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "确认文字不正确，请输入“注销账号”", null);
        }
        String inputPassword = password == null ? "" : password.trim();
        if (!passwordEncoder.matches(inputPassword, user.getPassword())) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR.getCode(), "密码错误，无法注销账号", null);
        }
        userMapper.deleteById(userId);
    }

    private User requireUser(Long userId) {
        User user = userId == null ? null : userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR.getCode(), "用户不存在", null);
        }
        return user;
    }

    private String format(LocalDateTime value) {
        return value == null ? null : value.format(DTF);
    }
}
