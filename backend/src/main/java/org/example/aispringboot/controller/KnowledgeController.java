package org.example.aispringboot.controller;

import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.annotation.Resource;
import org.example.aispringboot.common.Result;
import org.example.aispringboot.entity.KnowledgeArticle;
import org.example.aispringboot.service.AdminAuditService;
import org.example.aispringboot.service.KnowledgeService;
import org.example.aispringboot.util.JwtTokenUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    @Resource
    private KnowledgeService knowledgeService;
    @Resource
    private AdminAuditService adminAuditService;

    @GetMapping("/category/tree")
    public Result<List<Map<String, Object>>> categoryTree() {
        return Result.ok(knowledgeService.categoryTree());
    }

    @GetMapping("/article/page")
    public Result<Map<String, Object>> articlePage(
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String sort) {
        return Result.ok(knowledgeService.articlePage(currentPage, pageSize, title, status, categoryId, sort));
    }

    @GetMapping("/article/{id}")
    public Result<Map<String, Object>> articleDetail(
            @PathVariable String id,
            @RequestParam(defaultValue = "false") Boolean countView) {
        return Result.ok(knowledgeService.articleDetail(id, Boolean.TRUE.equals(countView)));
    }

    @PreAuthorize("hasAuthority('ROLE_2')")
    @PostMapping("/article")
    public Result<Map<String, Object>> createArticle(@RequestBody KnowledgeArticle body) {
        String token = JwtTokenUtil.getCurrentToken();
        DecodedJWT jwt = JwtTokenUtil.verifyToken(token);
        Long userId = jwt.getClaim("userId").asLong();
        String id = knowledgeService.createArticle(body, userId);
        adminAuditService.record("CREATE_ARTICLE", "KNOWLEDGE_ARTICLE", id, body.getTitle());
        return Result.ok(Map.of("id", id));
    }

    @PreAuthorize("hasAuthority('ROLE_2')")
    @PutMapping("/article/{id}")
    public Result<Void> updateArticle(@PathVariable String id, @RequestBody KnowledgeArticle body) {
        knowledgeService.updateArticle(id, body);
        adminAuditService.record("UPDATE_ARTICLE", "KNOWLEDGE_ARTICLE", id, body.getTitle());
        return Result.ok();
    }

    @PreAuthorize("hasAuthority('ROLE_2')")
    @PutMapping("/article/{id}/status")
    public Result<Void> changeStatus(@PathVariable String id, @RequestBody Map<String, Object> body) {
        Object status = body.get("status");
        knowledgeService.changeStatus(id, status == null ? null : String.valueOf(status));
        adminAuditService.record("CHANGE_ARTICLE_STATUS", "KNOWLEDGE_ARTICLE", id, "status=" + status);
        return Result.ok();
    }

    @PreAuthorize("hasAuthority('ROLE_2')")
    @DeleteMapping("/article/{id}")
    public Result<Void> deleteArticle(@PathVariable String id) {
        knowledgeService.deleteArticle(id);
        adminAuditService.record("DELETE_ARTICLE", "KNOWLEDGE_ARTICLE", id, null);
        return Result.ok();
    }
}
