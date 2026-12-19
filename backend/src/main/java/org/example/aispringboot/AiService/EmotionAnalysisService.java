package org.example.aispringboot.AiService;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.example.aispringboot.entity.EmotionDiary;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

/**
 * 情绪日记 AI 分析服务
 * <p>
 * 提交日记后调用大模型生成结构化情绪分析，结果以 JSON 字符串存入 ai_emotion_analysis。
 * 分析失败不影响日记正常保存。
 */
@Service
public class EmotionAnalysisService {

    private static final String SYSTEM_PROMPT = """
            你是一名心理健康分析助手。请根据用户的情绪日记内容进行温和、客观的情绪分析。
            你不是医生，不做疾病诊断、不下医学结论、不提供用药或停药建议，你的分析不能替代专业评估。
            只输出一个 JSON 对象，不要输出 markdown 代码块或任何多余文字。
            JSON 字段要求如下：
            {
              "primaryEmotion": "主要情绪，2-4个字",
              "riskLevel": "风险等级，只能是字符串 0/1/2/3：0正常 1关注 2预警 3危机",
              "emotionScore": 情绪强度，0-100 的整数，数值越大越需要关注,
              "emotionType": "情绪性质：正常情绪/正向情绪/负向情绪/高风险情绪",
              "professionalAdvice": "一段温和专业的建议，50字以内",
              "riskDescription": "风险描述，30字以内",
              "suggestions": ["改善建议1", "改善建议2", "改善建议3"]
            }
            如果日记中出现自伤、自杀、伤害他人等高风险表述，riskLevel 必须为 "3"，
            riskDescription 要直接建议立即联系身边可信任的人、专业心理援助或紧急服务，不得淡化风险或鼓励保密。
            不要提供自伤、自杀或伤害他人的方法或细节，也不要美化这些行为。
            """;

    private final ChatClient chatClient;

    public EmotionAnalysisService(OpenAiChatModel openAiChatModel) {
        this.chatClient = ChatClient.builder(openAiChatModel).build();
    }

    /**
     * 分析情绪日记，返回结构化 JSON 字符串；失败返回 null
     */
    public String analyze(EmotionDiary diary) {
        if (diary == null) {
            return null;
        }
        try {
            String userPrompt = String.format(
                    "主要情绪：%s\n情绪评分：%s/10\n睡眠质量：%s/5\n压力水平：%s/5\n情绪触发因素：%s\n日记内容：%s",
                    valueOrDash(diary.getDominantEmotion()),
                    valueOrDash(diary.getMoodScore()),
                    valueOrDash(diary.getSleepQuality()),
                    valueOrDash(diary.getStressLevel()),
                    valueOrDash(diary.getEmotionTriggers()),
                    valueOrDash(diary.getDiaryContent()));
            String content = chatClient.prompt()
                    .system(SYSTEM_PROMPT)
                    .user(userPrompt)
                    .call()
                    .content();
            if (content == null || content.isBlank()) {
                return null;
            }
            String json = extractJson(content);
            if (json == null) {
                return null;
            }
            JSONObject obj = JSONUtil.parseObj(json);
            if (!obj.containsKey("primaryEmotion") || !obj.containsKey("riskLevel")) {
                return null;
            }
            // 统一字段类型，便于前端直接使用
            obj.set("riskLevel", String.valueOf(obj.get("riskLevel")));
            if (obj.get("emotionScore") instanceof Number number) {
                obj.set("emotionScore", Math.max(0, Math.min(100, number.intValue())));
            } else {
                return null;
            }
            if (obj.get("suggestions") == null) {
                obj.set("suggestions", new ArrayList<>());
            }
            obj.set("analyzeTime", System.currentTimeMillis());
            return obj.toString();
        } catch (Exception e) {
            // AI 分析失败不阻塞日记保存
            return null;
        }
    }

    /**
     * 兼容模型输出中带 ```json 代码块或前后说明文字的情况，提取 JSON 主体
     */
    private String extractJson(String content) {
        String text = content.trim();
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start < 0 || end <= start) {
            return null;
        }
        return text.substring(start, end + 1);
    }

    private String valueOrDash(Object value) {
        return value == null || String.valueOf(value).isBlank() ? "未填写" : String.valueOf(value);
    }
}
