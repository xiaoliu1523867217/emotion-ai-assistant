package org.example.aispringboot.controller;

import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.example.aispringboot.DTO.command.EmotionDiaryCommandDTO;
import org.example.aispringboot.common.Result;
import org.example.aispringboot.service.EmotionDiaryService;
import org.example.aispringboot.util.JwtTokenUtil;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 前台：情绪日记
 */
@RestController
@RequestMapping("/api/emotion-diary")
public class EmotionDiaryFrontController {

    @Resource
    private EmotionDiaryService emotionDiaryService;

    /**
     * 查询今日情绪日记
     */
    @GetMapping("/today")
    public Result<Map<String, Object>> today() {
        return Result.ok(emotionDiaryService.getTodayDiary(currentUserId()));
    }

    /**
     * 提交今日情绪日记
     */
    @PostMapping
    public Result<Map<String, Object>> save(@Valid @RequestBody EmotionDiaryCommandDTO dto) {
        return Result.ok(emotionDiaryService.saveTodayDiary(currentUserId(), dto));
    }

    /**
     * 当前用户的历史情绪日记分页
     */
    @GetMapping("/page")
    public Result<Map<String, Object>> page(
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.ok(emotionDiaryService.myPage(currentUserId(), currentPage, pageSize));
    }

    private Long currentUserId() {
        String token = JwtTokenUtil.getCurrentToken();
        DecodedJWT jwt = JwtTokenUtil.verifyToken(token);
        return jwt.getClaim("userId").asLong();
    }
}
