package org.example.aispringboot.controller;

import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.example.aispringboot.AiService.PsychologicalSupportService;
import org.example.aispringboot.DTO.command.ConsultationStreamDTO;
import org.example.aispringboot.util.JwtTokenUtil;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 纯单元测试：验证 SSE 接口的错误事件与正常事件格式。
 * 不启动 Spring 容器、不连数据库、不调用大模型：服务与 JWT 工具类均被 mock。
 */
class PsychologicalChatSseTest {

    private PsychologicalChat controllerWith(PsychologicalSupportService service) {
        PsychologicalChat controller = new PsychologicalChat();
        ReflectionTestUtils.setField(controller, "psychologicalSupportService", service);
        return controller;
    }

    private static ConsultationStreamDTO dto(String sessionId, String message) {
        ConsultationStreamDTO dto = new ConsultationStreamDTO();
        dto.setSessionId(sessionId);
        dto.setUserMessage(message);
        return dto;
    }

    private static List<ServerSentEvent<String>> collect(PsychologicalChat controller, ConsultationStreamDTO dto) {
        return controller.streamChat(dto).collectList().block();
    }

    @Test
    void blankSessionId_shouldReturnErrorSseEvent() {
        List<ServerSentEvent<String>> events = collect(controllerWith(mock(PsychologicalSupportService.class)),
                dto("  ", "你好"));
        assertThat(events).hasSize(1);
        assertThat(events.get(0).event()).isEqualTo("error");
        assertThat(events.get(0).data()).contains("\"code\":\"400\"").contains("sessionId不能为空");
    }

    @Test
    void blankMessage_shouldReturnErrorSseEvent() {
        List<ServerSentEvent<String>> events = collect(controllerWith(mock(PsychologicalSupportService.class)),
                dto("session_1", ""));
        assertThat(events).hasSize(1);
        assertThat(events.get(0).event()).isEqualTo("error");
        assertThat(events.get(0).data()).contains("消息内容不能为空");
    }

    @Test
    void tooLongMessage_shouldReturnErrorSseEvent() {
        String longMessage = "字".repeat(2001);
        List<ServerSentEvent<String>> events = collect(controllerWith(mock(PsychologicalSupportService.class)),
                dto("session_1", longMessage));
        assertThat(events).hasSize(1);
        assertThat(events.get(0).event()).isEqualTo("error");
        assertThat(events.get(0).data()).contains("消息内容最多2000个字符");
    }

    @Test
    void normalFlow_shouldEmitMessageThenDone() {
        PsychologicalSupportService service = mock(PsychologicalSupportService.class);
        when(service.streamPsychologicalChat(anyString(), anyString(), anyLong()))
                .thenReturn(Flux.just("你好", "，我是AI助手"));

        DecodedJWT jwt = mock(DecodedJWT.class);
        Claim userIdClaim = mock(Claim.class);
        when(userIdClaim.asLong()).thenReturn(1L);
        when(jwt.getClaim("userId")).thenReturn(userIdClaim);

        try (MockedStatic<JwtTokenUtil> mocked = Mockito.mockStatic(JwtTokenUtil.class)) {
            mocked.when(JwtTokenUtil::getCurrentToken).thenReturn("test-token");
            mocked.when(() -> JwtTokenUtil.verifyToken("test-token")).thenReturn(jwt);

            List<ServerSentEvent<String>> events = collect(controllerWith(service), dto("session_1", "你好"));

            assertThat(events).hasSize(3);
            assertThat(events.get(0).event()).isEqualTo("message");
            assertThat(events.get(0).data()).contains("\"code\":\"200\"").contains("你好");
            assertThat(events.get(1).event()).isEqualTo("message");
            assertThat(events.get(1).data()).contains("我是AI助手");
            assertThat(events.get(2).event()).isEqualTo("done");
            assertThat(events.get(2).data()).isEqualTo("{}");
        }
    }
}
