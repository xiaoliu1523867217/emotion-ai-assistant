package org.example.aispringboot.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.example.aispringboot.entity.AdminAuditLog;
import org.example.aispringboot.mapper.AdminAuditLogMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 纯单元测试：审计写入失败不影响业务、操作人取自 SecurityContext、分页参数被钳制。
 */
class AdminAuditServiceTest {

    private AdminAuditService service;
    private AdminAuditLogMapper mapper;

    @BeforeEach
    void setUp() {
        service = new AdminAuditService();
        mapper = mock(AdminAuditLogMapper.class);
        ReflectionTestUtils.setField(service, "adminAuditLogMapper", mapper);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin_user", null, List.of()));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void record_shouldCaptureOperatorAndClampDetail() {
        String longDetail = "x".repeat(600);
        service.record("VIEW_DIARY", "EmotionDiary", 42L, longDetail);

        org.mockito.ArgumentCaptor<AdminAuditLog> captor = org.mockito.ArgumentCaptor.forClass(AdminAuditLog.class);
        verify(mapper).insert(captor.capture());
        AdminAuditLog log = captor.getValue();
        assertThat(log.getOperatorUsername()).isEqualTo("admin_user");
        assertThat(log.getAction()).isEqualTo("VIEW_DIARY");
        assertThat(log.getTargetType()).isEqualTo("EmotionDiary");
        assertThat(log.getTargetId()).isEqualTo("42");
        assertThat(log.getDetail()).hasSize(480);
        assertThat(log.getCreatedAt()).isNotNull();
    }

    @Test
    void record_whenDbFails_shouldNotThrow() {
        doThrow(new RuntimeException("db down")).when(mapper).insert(any(AdminAuditLog.class));
        service.record("DELETE_ARTICLE", "Article", 1L, "test");
    }

    @Test
    void record_withoutAuth_shouldUseUnknown() {
        SecurityContextHolder.clearContext();
        service.record("ACTION", null, null, null);

        org.mockito.ArgumentCaptor<AdminAuditLog> captor = org.mockito.ArgumentCaptor.forClass(AdminAuditLog.class);
        verify(mapper).insert(captor.capture());
        assertThat(captor.getValue().getOperatorUsername()).isEqualTo("unknown");
        assertThat(captor.getValue().getDetail()).isEmpty();
        assertThat(captor.getValue().getTargetId()).isNull();
    }

    @Test
    void page_shouldClampPaginationParams() {
        when(mapper.selectCount(any(Wrapper.class))).thenReturn(500L);
        when(mapper.selectList(any(Wrapper.class))).thenReturn(List.of());

        Map<String, Object> result = service.page(0, 999);

        assertThat(result.get("currentPage")).isEqualTo(1);
        assertThat(result.get("pageSize")).isEqualTo(100);
        assertThat(result.get("total")).isEqualTo(500L);
        assertThat(result.get("records")).isEqualTo(List.of());
    }

    @Test
    void page_shouldFormatCreatedAt() {
        AdminAuditLog log = AdminAuditLog.builder()
                .id(1L).operatorUsername("admin").action("VIEW")
                .createdAt(java.time.LocalDateTime.of(2026, 12, 19, 8, 30, 0))
                .build();
        when(mapper.selectCount(any(Wrapper.class))).thenReturn(1L);
        when(mapper.selectList(any(Wrapper.class))).thenReturn(List.of(log));

        Map<String, Object> result = service.page(1, 10);
        List<Map<String, Object>> records = (List<Map<String, Object>>) result.get("records");

        assertThat(records).hasSize(1);
        assertThat(records.get(0).get("createdAt")).isEqualTo("2026-12-19 08:30:00");
    }
}
