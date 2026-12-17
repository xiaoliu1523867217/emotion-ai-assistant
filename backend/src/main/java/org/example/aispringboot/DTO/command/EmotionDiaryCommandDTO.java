package org.example.aispringboot.DTO.command;

import lombok.Data;

/**
 * 情绪日记提交参数
 */
@Data
public class EmotionDiaryCommandDTO {

    /** 情绪评分 1-10 */
    private Integer moodScore;

    /** 主要情绪 */
    private String dominantEmotion;

    /** 情绪触发因素 */
    private String emotionTriggers;

    /** 日记内容 */
    private String diaryContent;

    /** 睡眠质量 1-5 */
    private Integer sleepQuality;

    /** 压力水平 1-5 */
    private Integer stressLevel;
}
