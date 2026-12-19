package org.example.aispringboot.controller;

import jakarta.annotation.Resource;
import org.example.aispringboot.common.Result;
import org.example.aispringboot.service.AdminAuditService;
import org.example.aispringboot.service.EmotionDiaryService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@PreAuthorize("hasAuthority('ROLE_2')")
@RestController
@RequestMapping("/api/emotion-diary/admin")
public class EmotionDiaryController {

    @Resource
    private EmotionDiaryService emotionDiaryService;
    @Resource
    private AdminAuditService adminAuditService;

    @GetMapping("/page")
    public Result<Map<String, Object>> page(
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String moodScoreRange) {
        Map<String, Object> result = emotionDiaryService.adminPage(currentPage, pageSize, userId, moodScoreRange);
        adminAuditService.record("VIEW_EMOTION_DIARIES", "EMOTION_DIARY", null,
                "userId=" + userId + ", moodScoreRange=" + moodScoreRange);
        return Result.ok(result);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        emotionDiaryService.deleteById(id);
        adminAuditService.record("DELETE_EMOTION_DIARY", "EMOTION_DIARY", id, null);
        return Result.ok();
    }
}
