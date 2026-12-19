package org.example.aispringboot.DTO.command;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 情绪日记提交参数
 */
@Data
public class EmotionDiaryCommandDTO {

    /** 情绪评分 1-10 */
    @NotNull(message = "请选择1-10分的情绪评分")
    @Min(value = 1, message = "情绪评分必须在1-10之间")
    @Max(value = 10, message = "情绪评分必须在1-10之间")
    private Integer moodScore;

    /** 主要情绪 */
    @NotBlank(message = "请选择主要情绪")
    @Size(max = 50, message = "主要情绪最多50个字符")
    private String dominantEmotion;

    /** 情绪触发因素 */
    @Size(max = 1000, message = "情绪触发因素最多1000个字符")
    private String emotionTriggers;

    /** 日记内容 */
    @Size(max = 2000, message = "日记内容最多2000个字符")
    private String diaryContent;

    /** 睡眠质量 1-5 */
    @Min(value = 1, message = "睡眠质量必须在1-5之间")
    @Max(value = 5, message = "睡眠质量必须在1-5之间")
    private Integer sleepQuality;

    /** 压力水平 1-5 */
    @Min(value = 1, message = "压力水平必须在1-5之间")
    @Max(value = 5, message = "压力水平必须在1-5之间")
    private Integer stressLevel;
}
