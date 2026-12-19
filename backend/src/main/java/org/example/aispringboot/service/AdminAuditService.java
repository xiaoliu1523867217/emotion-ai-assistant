package org.example.aispringboot.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.aispringboot.entity.AdminAuditLog;
import org.example.aispringboot.mapper.AdminAuditLogMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员敏感操作审计：谁在什么时候查看/修改了哪条数据。
 */
@Slf4j
@Service
public class AdminAuditService {

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private AdminAuditLogMapper adminAuditLogMapper;

    /**
     * 写入一条审计记录。审计写入失败只记应用日志，不阻断正常业务。
     */
    public void record(String action, String targetType, Object targetId, String detail) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String operator = authentication == null ? "unknown" : String.valueOf(authentication.getName());
            String safeDetail = StrUtil.sub(detail == null ? "" : detail, 0, 480);
            adminAuditLogMapper.insert(AdminAuditLog.builder()
                    .operatorUsername(operator)
                    .action(action)
                    .targetType(targetType)
                    .targetId(targetId == null ? null : String.valueOf(targetId))
                    .detail(safeDetail)
                    .createdAt(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            log.warn("写入管理员审计日志失败，action={}，原因={}", action, e.getMessage());
        }
    }

    public Map<String, Object> page(int currentPage, int pageSize) {
        int safePage = Math.max(1, currentPage);
        int safeSize = Math.min(100, Math.max(1, pageSize));

        LambdaQueryWrapper<AdminAuditLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(AdminAuditLog::getCreatedAt).orderByDesc(AdminAuditLog::getId);
        Long total = adminAuditLogMapper.selectCount(wrapper);
        wrapper.last("LIMIT " + (long) (safePage - 1) * safeSize + ", " + safeSize);

        List<Map<String, Object>> records = new ArrayList<>();
        for (AdminAuditLog item : adminAuditLogMapper.selectList(wrapper)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getId());
            row.put("operatorUsername", item.getOperatorUsername());
            row.put("action", item.getAction());
            row.put("targetType", item.getTargetType());
            row.put("targetId", item.getTargetId());
            row.put("detail", item.getDetail());
            row.put("createdAt", item.getCreatedAt() == null ? null : item.getCreatedAt().format(DTF));
            records.add(row);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("currentPage", safePage);
        result.put("pageSize", safeSize);
        return result;
    }
}
