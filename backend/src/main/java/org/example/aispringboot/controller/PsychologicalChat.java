package org.example.aispringboot.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.aispringboot.AiService.PsychologicalSupportService;
import org.example.aispringboot.AiService.StructOutPut;
import org.example.aispringboot.DTO.command.ConsultationSessionCreateDTO;
import org.example.aispringboot.DTO.command.ConsultationStreamDTO;
import org.example.aispringboot.common.Result;
import org.example.aispringboot.common.ResultCode;
import org.example.aispringboot.exception.BusinessException;
import org.example.aispringboot.service.AdminAuditService;
import org.example.aispringboot.service.ConsultationSessionService;
import org.example.aispringboot.util.JwtTokenUtil;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/psychological-chat")
public class PsychologicalChat {

    @Resource
    private PsychologicalSupportService psychologicalSupportService;

    @Resource
    private ConsultationSessionService consultationSessionService;
    @Resource
    private AdminAuditService adminAuditService;

    @PostMapping("/session/start")
    public Result<StructOutPut.StreamChatSession> startSession(@Valid @RequestBody ConsultationSessionCreateDTO createDTO) {
        // 获取当前用户
        Long userId = currentUserId();
        StructOutPut.StreamChatSession result = psychologicalSupportService.startSession(userId, createDTO);
        return Result.ok(result);
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> streamChat(@RequestBody(required = false) ConsultationStreamDTO streamDTO) {
        // 流式接口统一用 SSE error 事件返回校验/业务错误，避免返回普通 JSON 导致前端 SSE 解析异常
        if (streamDTO == null || StrUtil.isBlank(streamDTO.getSessionId())) {
            return Flux.just(errorEvent(ResultCode.PARAM_ERROR.getCode(), "sessionId不能为空"));
        }
        if (StrUtil.isBlank(streamDTO.getUserMessage())) {
            return Flux.just(errorEvent(ResultCode.PARAM_ERROR.getCode(), "消息内容不能为空"));
        }
        if (streamDTO.getUserMessage().length() > 2000) {
            return Flux.just(errorEvent(ResultCode.PARAM_ERROR.getCode(), "消息内容最多2000个字符"));
        }
        // 获取当前用户
        Long userId = currentUserId();
        if (userId == null) {
            return Flux.just(errorEvent(ResultCode.UNAUTHORIZED.getCode(), "用户未登录"));
        }
        // 开始流式对话（传入当前用户，由服务层校验会话归属）
        return psychologicalSupportService.streamPsychologicalChat(streamDTO.getSessionId(), streamDTO.getUserMessage(), userId)
                .map(fragment -> ServerSentEvent.<String>builder()
                        .event("message")
                        .data(JSONUtil.toJsonStr(Result.ok(Map.of("content", fragment, "type", "normal"))))
                        .build())
                .concatWith(Flux.just(ServerSentEvent.<String>builder()
                        .event("done")
                        .data("{}")
                        .build()))
                .onErrorResume(e -> {
                    if (e instanceof BusinessException be) {
                        return Flux.just(errorEvent(be.getCode(), be.getMessage()));
                    }
                    log.error("流式对话异常", e);
                    return Flux.just(errorEvent(ResultCode.SYSTEM_ERROR.getCode(), "AI服务暂时不可用，请稍后重试"));
                });
    }

    private ServerSentEvent<String> errorEvent(String code, String msg) {
        return ServerSentEvent.<String>builder()
                .event("error")
                .data(JSONUtil.toJsonStr(Result.error(code, msg)))
                .build();
    }

    /**
     * 前台：当前用户的会话分页列表
     */
    @GetMapping("/sessions/page")
    public Result<Map<String, Object>> sessionPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.ok(consultationSessionService.frontPage(currentUserId(), pageNum, pageSize));
    }

    /**
     * 前台：会话消息详情（校验会话归属）
     */
    @GetMapping("/session/{id}")
    public Result<List<Map<String, Object>>> sessionDetail(@PathVariable Long id) {
        return Result.ok(consultationSessionService.getOwnedMessages(id, currentUserId()));
    }

    /**
     * 前台：删除会话（校验会话归属）
     */
    @DeleteMapping("/session/{id}")
    public Result<Void> deleteSession(@PathVariable Long id) {
        consultationSessionService.deleteSession(id, currentUserId());
        return Result.ok();
    }

    /**
     * 后台：全部会话分页列表
     */
    @PreAuthorize("hasAuthority('ROLE_2')")
    @GetMapping("/session")
    public Result<Map<String, Object>> adminSessionPage(
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = consultationSessionService.adminPage(currentPage, pageSize);
        adminAuditService.record("VIEW_CONSULTATION_SESSIONS", "CONSULTATION_SESSION", null,
                "currentPage=" + currentPage + ", pageSize=" + pageSize);
        return Result.ok(result);
    }

    /**
     * 后台：会话消息详情
     */
    @PreAuthorize("hasAuthority('ROLE_2')")
    @GetMapping("/session/{id}/messages")
    public Result<List<Map<String, Object>>> adminSessionMessages(@PathVariable Long id) {
        List<Map<String, Object>> messages = consultationSessionService.getMessages(id);
        adminAuditService.record("VIEW_CONSULTATION_MESSAGES", "CONSULTATION_SESSION", id, null);
        return Result.ok(messages);
    }

    private Long currentUserId() {
        String token = JwtTokenUtil.getCurrentToken();
        DecodedJWT jwt = JwtTokenUtil.verifyToken(token);
        return jwt.getClaim("userId").asLong();
    }
}
