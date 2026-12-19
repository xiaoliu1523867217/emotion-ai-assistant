package org.example.aispringboot.AiService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.openai.OpenAiChatModel;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * 纯单元测试：只验证 AI 输出解析与字段兜底逻辑，不调用大模型、不连数据库。
 */
class EmotionAnalysisServiceTest {

    private EmotionAnalysisService service;

    @BeforeEach
    void setUp() {
        service = new EmotionAnalysisService(mock(OpenAiChatModel.class));
    }

    private Method privateMethod(String name, Class<?>... paramTypes) throws Exception {
        Method method = EmotionAnalysisService.class.getDeclaredMethod(name, paramTypes);
        method.setAccessible(true);
        return method;
    }

    @Test
    void extractJson_shouldStripCodeFence() throws Exception {
        String raw = "```json\n{\"primaryEmotion\":\"开心\",\"riskLevel\":\"0\"}\n```";
        String result = (String) privateMethod("extractJson", String.class).invoke(service, raw);
        assertThat(result).isEqualTo("{\"primaryEmotion\":\"开心\",\"riskLevel\":\"0\"}");
    }

    @Test
    void extractJson_shouldStripSurroundingText() throws Exception {
        String raw = "分析如下：{\"primaryEmotion\":\"平静\"} 以上仅供参考";
        String result = (String) privateMethod("extractJson", String.class).invoke(service, raw);
        assertThat(result).isEqualTo("{\"primaryEmotion\":\"平静\"}");
    }

    @Test
    void extractJson_shouldReturnNullWhenNoJson() throws Exception {
        String result = (String) privateMethod("extractJson", String.class).invoke(service, "抱歉，无法分析");
        assertThat(result).isNull();
    }

    @Test
    void extractJson_shouldKeepPlainJson() throws Exception {
        String raw = "{\"riskLevel\":\"3\"}";
        String result = (String) privateMethod("extractJson", String.class).invoke(service, raw);
        assertThat(result).isEqualTo(raw);
    }

    @Test
    void valueOrDash_shouldUsePlaceholderForBlank() throws Exception {
        Method method = privateMethod("valueOrDash", Object.class);
        assertThat(method.invoke(service, (Object) null)).isEqualTo("未填写");
        assertThat(method.invoke(service, "   ")).isEqualTo("未填写");
        assertThat(method.invoke(service, "焦虑")).isEqualTo("焦虑");
        assertThat(method.invoke(service, 7)).isEqualTo("7");
    }
}
