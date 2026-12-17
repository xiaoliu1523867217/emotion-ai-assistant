package org.example.aispringboot.service;

import jakarta.annotation.Resource;
import org.example.aispringboot.entity.ConsultationMessage;
import org.example.aispringboot.entity.ConsultationSession;
import org.example.aispringboot.entity.EmotionDiary;
import org.example.aispringboot.entity.User;
import org.example.aispringboot.mapper.ConsultationMessageMapper;
import org.example.aispringboot.mapper.ConsultationSessionMapper;
import org.example.aispringboot.mapper.EmotionDiaryMapper;
import org.example.aispringboot.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 数据分析概览服务
 */
@Service
public class DataAnalyticsService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private EmotionDiaryMapper emotionDiaryMapper;

    @Resource
    private ConsultationSessionMapper consultationSessionMapper;

    @Resource
    private ConsultationMessageMapper consultationMessageMapper;

    public Map<String, Object> overview() {
        List<User> users = userMapper.selectList(null);
        List<EmotionDiary> diaries = emotionDiaryMapper.selectList(null);
        List<ConsultationSession> sessions = consultationSessionMapper.selectList(null);
        List<ConsultationMessage> messages = consultationMessageMapper.selectList(null);

        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(25);
        List<LocalDate> dates = new ArrayList<>();
        for (LocalDate d = startDate; !d.isAfter(today); d = d.plusDays(1)) {
            dates.add(d);
        }

        // 每个会话最后一条消息的时间
        Map<Long, LocalDateTime> lastMessageTime = new HashMap<>();
        for (ConsultationMessage message : messages) {
            if (message.getSessionId() == null || message.getCreatedAt() == null) {
                continue;
            }
            LocalDateTime prev = lastMessageTime.get(message.getSessionId());
            if (prev == null || message.getCreatedAt().isAfter(prev)) {
                lastMessageTime.put(message.getSessionId(), message.getCreatedAt());
            }
        }

        // ========== 系统概览 ==========
        long todayNewDiaries = diaries.stream()
                .filter(d -> today.equals(d.getDiaryDate()))
                .count();
        long todayNewSessions = sessions.stream()
                .filter(s -> s.getStartedAt() != null && today.equals(s.getStartedAt().toLocalDate()))
                .count();
        double avgMoodScore = round1(diaries.stream()
                .filter(d -> d.getMoodScore() != null)
                .mapToInt(EmotionDiary::getMoodScore)
                .average()
                .orElse(0));

        Set<Long> activeUserIds = new HashSet<>();
        for (EmotionDiary d : diaries) {
            if (d.getUserId() != null && d.getDiaryDate() != null && !d.getDiaryDate().isBefore(startDate)) {
                activeUserIds.add(d.getUserId());
            }
        }
        for (ConsultationSession s : sessions) {
            if (s.getUserId() != null && s.getStartedAt() != null && !s.getStartedAt().toLocalDate().isBefore(startDate)) {
                activeUserIds.add(s.getUserId());
            }
        }

        Map<String, Object> systemOverview = new LinkedHashMap<>();
        systemOverview.put("totalUsers", users.size());
        systemOverview.put("activeUsers", activeUserIds.size());
        systemOverview.put("totalDiaries", diaries.size());
        systemOverview.put("todayNewDiaries", todayNewDiaries);
        systemOverview.put("totalSessions", sessions.size());
        systemOverview.put("todayNewSessions", todayNewSessions);
        systemOverview.put("avgMoodScore", avgMoodScore);

        // ========== 每日情绪趋势 ==========
        List<Map<String, Object>> emotionTrend = new ArrayList<>();
        for (LocalDate date : dates) {
            List<EmotionDiary> dayDiaries = diaries.stream()
                    .filter(d -> date.equals(d.getDiaryDate()))
                    .toList();
            double avg = round1(dayDiaries.stream()
                    .filter(d -> d.getMoodScore() != null)
                    .mapToInt(EmotionDiary::getMoodScore)
                    .average()
                    .orElse(0));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("date", date.toString());
            row.put("avgMoodScore", avg);
            row.put("recordCount", dayDiaries.size());
            emotionTrend.add(row);
        }

        // ========== 咨询统计 ==========
        long durationSum = 0;
        int durationSessions = 0;
        Set<Long> consultUserIds = new HashSet<>();
        for (ConsultationSession s : sessions) {
            if (s.getUserId() != null) {
                consultUserIds.add(s.getUserId());
            }
            if (s.getStartedAt() != null) {
                LocalDateTime end = lastMessageTime.getOrDefault(s.getId(), s.getStartedAt());
                long minutes = Math.max(0, Duration.between(s.getStartedAt(), end).toMinutes());
                durationSum += minutes;
                durationSessions++;
            }
        }
        double avgDuration = durationSessions == 0 ? 0 : round1((double) durationSum / durationSessions);

        List<Map<String, Object>> consultDailyTrend = new ArrayList<>();
        for (LocalDate date : dates) {
            List<ConsultationSession> daySessions = sessions.stream()
                    .filter(s -> s.getStartedAt() != null && date.equals(s.getStartedAt().toLocalDate()))
                    .toList();
            Set<Long> dayUsers = new HashSet<>();
            for (ConsultationSession s : daySessions) {
                if (s.getUserId() != null) {
                    dayUsers.add(s.getUserId());
                }
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("date", date.toString());
            row.put("sessionCount", daySessions.size());
            row.put("userCount", dayUsers.size());
            consultDailyTrend.add(row);
        }

        Map<String, Object> consultationStats = new LinkedHashMap<>();
        consultationStats.put("totalSessions", sessions.size());
        consultationStats.put("avgDuration", avgDuration);
        consultationStats.put("activeUsers", consultUserIds.size());
        consultationStats.put("dailyTrend", consultDailyTrend);

        // ========== 用户活跃趋势 ==========
        List<Map<String, Object>> activityTrend = new ArrayList<>();
        for (LocalDate date : dates) {
            Set<Long> dayActiveUsers = new HashSet<>();
            Set<Long> dayDiaryUsers = new HashSet<>();
            Set<Long> dayConsultUsers = new HashSet<>();
            for (EmotionDiary d : diaries) {
                if (date.equals(d.getDiaryDate()) && d.getUserId() != null) {
                    dayDiaryUsers.add(d.getUserId());
                    dayActiveUsers.add(d.getUserId());
                }
            }
            for (ConsultationSession s : sessions) {
                if (s.getStartedAt() != null && date.equals(s.getStartedAt().toLocalDate()) && s.getUserId() != null) {
                    dayConsultUsers.add(s.getUserId());
                    dayActiveUsers.add(s.getUserId());
                }
            }
            long newUsers = users.stream()
                    .filter(u -> u.getCreatedAt() != null && date.equals(u.getCreatedAt().toLocalDate()))
                    .count();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("date", date.toString());
            row.put("activeUsers", dayActiveUsers.size());
            row.put("newUsers", newUsers);
            row.put("diaryUsers", dayDiaryUsers.size());
            row.put("consultationUsers", dayConsultUsers.size());
            activityTrend.add(row);
        }

        Map<String, Object> userActivity = new LinkedHashMap<>();
        userActivity.put("dailyTrend", activityTrend);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("systemOverview", systemOverview);
        result.put("emotionTrend", emotionTrend);
        result.put("consultationStats", consultationStats);
        result.put("userActivity", userActivity);
        return result;
    }

    private double round1(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
