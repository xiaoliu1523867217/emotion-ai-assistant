package org.example.aispringboot.controller;

import jakarta.annotation.Resource;
import org.example.aispringboot.common.Result;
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

    @GetMapping("/page")
    public Result<Map<String, Object>> page(
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String moodScoreRange) {
        return Result.ok(emotionDiaryService.adminPage(currentPage, pageSize, userId, moodScoreRange));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        emotionDiaryService.deleteById(id);
        return Result.ok();
    }
}
