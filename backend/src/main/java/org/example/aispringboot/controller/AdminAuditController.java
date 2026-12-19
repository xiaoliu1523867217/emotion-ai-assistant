package org.example.aispringboot.controller;

import jakarta.annotation.Resource;
import org.example.aispringboot.common.Result;
import org.example.aispringboot.service.AdminAuditService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 管理员审计日志查询（只读）
 */
@PreAuthorize("hasAuthority('ROLE_2')")
@RestController
@RequestMapping("/api/admin/audit-logs")
public class AdminAuditController {

    @Resource
    private AdminAuditService adminAuditService;

    @GetMapping
    public Result<Map<String, Object>> page(
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.ok(adminAuditService.page(currentPage, pageSize));
    }
}
