package org.example.aispringboot.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.example.aispringboot.AiService.EmotionAnalysisService;
import org.example.aispringboot.DTO.command.EmotionDiaryCommandDTO;
import org.example.aispringboot.common.ResultCode;
import org.example.aispringboot.entity.EmotionDiary;
import org.example.aispringboot.entity.User;
import org.example.aispringboot.exception.BusinessException;
import org.example.aispringboot.mapper.EmotionDiaryMapper;
import org.example.aispringboot.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 情绪日记服务
 */
@Service
public class EmotionDiaryService {

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private EmotionDiaryMapper emotionDiaryMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private EmotionAnalysisService emotionAnalysisService;

    /**
     * 后台分页查询：支持按用户ID、情绪评分区间筛选
     */
    public Map<String, Object> adminPage(int currentPage, int pageSize, String userId, String moodScoreRange) {
        LambdaQueryWrapper<EmotionDiary> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(userId)) {
            try {
                wrapper.eq(EmotionDiary::getUserId, Long.valueOf(userId.trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        if (StrUtil.isNotBlank(moodScoreRange)) {
            String[] parts = moodScoreRange.split("-");
            if (parts.length == 2) {
                try {
                    wrapper.ge(EmotionDiary::getMoodScore, Integer.valueOf(parts[0].trim()));
                    wrapper.le(EmotionDiary::getMoodScore, Integer.valueOf(parts[1].trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        wrapper.orderByDesc(EmotionDiary::getDiaryDate).orderByDesc(EmotionDiary::getId);

        Long total = emotionDiaryMapper.selectCount(wrapper);
        wrapper.last("LIMIT " + (currentPage - 1) * pageSize + ", " + pageSize);
        List<EmotionDiary> diaries = emotionDiaryMapper.selectList(wrapper);

        List<Map<String, Object>> records = new ArrayList<>();
        for (EmotionDiary diary : diaries) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", diary.getId());
            row.put("userId", diary.getUserId());
            User user = diary.getUserId() == null ? null : userMapper.selectById(diary.getUserId());
            row.put("username", user == null ? null : user.getUsername());
            row.put("nickname", user == null ? null : user.getNickname());
            row.put("diaryDate", diary.getDiaryDate() == null ? null : diary.getDiaryDate().toString());
            row.put("moodScore", diary.getMoodScore());
            row.put("dominantEmotion", diary.getDominantEmotion());
            row.put("emotionTriggers", diary.getEmotionTriggers());
            row.put("diaryContent", diary.getDiaryContent());
            row.put("sleepQuality", diary.getSleepQuality());
            row.put("stressLevel", diary.getStressLevel());
            row.put("aiEmotionAnalysis", diary.getAiEmotionAnalysis());
            row.put("createTime", diary.getCreatedAt() == null ? null : diary.getCreatedAt().format(DTF));
            row.put("updateTime", diary.getUpdatedAt() == null ? null : diary.getUpdatedAt().format(DTF));
            records.add(row);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("currentPage", currentPage);
        result.put("pageSize", pageSize);
        return result;
    }

    public void deleteById(Long id) {
        emotionDiaryMapper.deleteById(id);
    }

    /**
     * 前台：查询当前用户今天的情绪日记（没有则返回 null）
     */
    public Map<String, Object> getTodayDiary(Long userId) {
        LambdaQueryWrapper<EmotionDiary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EmotionDiary::getUserId, userId)
                .eq(EmotionDiary::getDiaryDate, LocalDate.now());
        EmotionDiary diary = emotionDiaryMapper.selectOne(wrapper);
        return diary == null ? null : toMap(diary);
    }

    /**
     * 前台：提交今日情绪日记（同一天重复提交则覆盖更新）
     */
    public Map<String, Object> saveTodayDiary(Long userId, EmotionDiaryCommandDTO dto) {
        if (dto.getMoodScore() == null || dto.getMoodScore() < 1 || dto.getMoodScore() > 10) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "请选择1-10分的情绪评分", null);
        }
        if (StrUtil.isBlank(dto.getDominantEmotion())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "请选择主要情绪", null);
        }
        LocalDate today = LocalDate.now();
        LambdaQueryWrapper<EmotionDiary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EmotionDiary::getUserId, userId)
                .eq(EmotionDiary::getDiaryDate, today);
        EmotionDiary existing = emotionDiaryMapper.selectOne(wrapper);
        LocalDateTime now = LocalDateTime.now();
        if (existing == null) {
            EmotionDiary diary = EmotionDiary.builder()
                    .userId(userId)
                    .diaryDate(today)
                    .moodScore(dto.getMoodScore())
                    .dominantEmotion(dto.getDominantEmotion().trim())
                    .emotionTriggers(dto.getEmotionTriggers())
                    .diaryContent(dto.getDiaryContent() == null ? "" : dto.getDiaryContent())
                    .sleepQuality(dto.getSleepQuality())
                    .stressLevel(dto.getStressLevel())
                    .createdAt(now)
                    .updatedAt(now)
                    .build();
            emotionDiaryMapper.insert(diary);
            return toMap(analyzeAndSave(diary, now));
        }
        existing.setMoodScore(dto.getMoodScore());
        existing.setDominantEmotion(dto.getDominantEmotion().trim());
        existing.setEmotionTriggers(dto.getEmotionTriggers());
        existing.setDiaryContent(dto.getDiaryContent() == null ? "" : dto.getDiaryContent());
        existing.setSleepQuality(dto.getSleepQuality());
        existing.setStressLevel(dto.getStressLevel());
        existing.setUpdatedAt(now);
        emotionDiaryMapper.updateById(existing);
        return toMap(analyzeAndSave(existing, now));
    }

    /**
     * 调用 AI 生成情绪分析并保存，失败时保持原样不影响日记保存
     */
    private EmotionDiary analyzeAndSave(EmotionDiary diary, LocalDateTime now) {
        String analysis = emotionAnalysisService.analyze(diary);
        if (analysis != null) {
            diary.setAiEmotionAnalysis(analysis);
            diary.setAiAnalysisUpdatedAt(now);
            emotionDiaryMapper.updateById(diary);
        }
        return diary;
    }

    /**
     * 前台：当前用户的情绪日记历史分页
     */
    public Map<String, Object> myPage(Long userId, int currentPage, int pageSize) {
        LambdaQueryWrapper<EmotionDiary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EmotionDiary::getUserId, userId)
                .orderByDesc(EmotionDiary::getDiaryDate)
                .orderByDesc(EmotionDiary::getId);
        Long total = emotionDiaryMapper.selectCount(wrapper);
        wrapper.last("LIMIT " + (currentPage - 1) * pageSize + ", " + pageSize);
        List<EmotionDiary> diaries = emotionDiaryMapper.selectList(wrapper);
        List<Map<String, Object>> records = new ArrayList<>();
        for (EmotionDiary diary : diaries) {
            records.add(toMap(diary));
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("currentPage", currentPage);
        result.put("pageSize", pageSize);
        return result;
    }

    private Map<String, Object> toMap(EmotionDiary diary) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", diary.getId());
        row.put("userId", diary.getUserId());
        row.put("diaryDate", diary.getDiaryDate() == null ? null : diary.getDiaryDate().toString());
        row.put("moodScore", diary.getMoodScore());
        row.put("dominantEmotion", diary.getDominantEmotion());
        row.put("emotionTriggers", diary.getEmotionTriggers());
        row.put("diaryContent", diary.getDiaryContent());
        row.put("sleepQuality", diary.getSleepQuality());
        row.put("stressLevel", diary.getStressLevel());
        row.put("aiEmotionAnalysis", diary.getAiEmotionAnalysis());
        row.put("aiAnalysisUpdatedAt", diary.getAiAnalysisUpdatedAt() == null ? null : diary.getAiAnalysisUpdatedAt().format(DTF));
        row.put("createTime", diary.getCreatedAt() == null ? null : diary.getCreatedAt().format(DTF));
        row.put("updateTime", diary.getUpdatedAt() == null ? null : diary.getUpdatedAt().format(DTF));
        return row;
    }
}
