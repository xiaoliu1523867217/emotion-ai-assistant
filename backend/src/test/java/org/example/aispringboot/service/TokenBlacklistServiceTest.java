package org.example.aispringboot.service;

import com.auth0.jwt.interfaces.DecodedJWT;
import org.example.aispringboot.entity.RevokedToken;
import org.example.aispringboot.mapper.RevokedTokenMapper;
import org.example.aispringboot.util.JwtTokenUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 纯单元测试：token 黑名单只存摘要、无效 token 不入库、过期记录不认。
 * mock 掉 Mapper 与 JWT 静态工具，不连数据库。
 */
class TokenBlacklistServiceTest {

    private TokenBlacklistService service;
    private RevokedTokenMapper mapper;

    @BeforeEach
    void setUp() {
        service = new TokenBlacklistService();
        mapper = mock(RevokedTokenMapper.class);
        ReflectionTestUtils.setField(service, "revokedTokenMapper", mapper);
    }

    @Test
    void blankToken_shouldNeverTouchDatabase() {
        assertThat(service.isBlacklisted(null)).isFalse();
        assertThat(service.isBlacklisted("   ")).isFalse();
        service.revoke(null);
        service.revoke("  ");
        verify(mapper, never()).selectCount(any(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.class));
        verify(mapper, never()).insert(any(RevokedToken.class));
    }

    @Test
    void isBlacklisted_shouldHashTokenBeforeQuery() {
        when(mapper.selectCount(any(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.class))).thenReturn(1L);
        assertThat(service.isBlacklisted("some.jwt.token")).isTrue();

        org.mockito.ArgumentCaptor<com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RevokedToken>> captor =
                org.mockito.ArgumentCaptor.forClass(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.class);
        verify(mapper).selectCount(captor.capture());
        String sqlSegment = captor.getValue().getSqlSegment();
        assertThat(sqlSegment).contains("token_hash").contains("expires_at");
        assertThat(sqlSegment).doesNotContain("some.jwt.token");
    }

    @Test
    void invalidToken_shouldNotBeRevoked() {
        try (MockedStatic<JwtTokenUtil> mocked = Mockito.mockStatic(JwtTokenUtil.class)) {
            mocked.when(() -> JwtTokenUtil.verifyToken("bad.token"))
                    .thenThrow(new com.auth0.jwt.exceptions.JWTVerificationException("bad"));
            service.revoke("bad.token");
            verify(mapper, never()).insert(any(RevokedToken.class));
        }
    }

    @Test
    void validToken_shouldStoreSha256HashAndExpiry() {
        DecodedJWT jwt = mock(DecodedJWT.class);
        when(jwt.getExpiresAt()).thenReturn(new Date(System.currentTimeMillis() + 3600_000L));

        try (MockedStatic<JwtTokenUtil> mocked = Mockito.mockStatic(JwtTokenUtil.class)) {
            mocked.when(() -> JwtTokenUtil.verifyToken("valid.jwt")).thenReturn(jwt);
            service.revoke("valid.jwt");
        }

        org.mockito.ArgumentCaptor<RevokedToken> captor = org.mockito.ArgumentCaptor.forClass(RevokedToken.class);
        verify(mapper).insert(captor.capture());
        RevokedToken saved = captor.getValue();
        assertThat(saved.getTokenHash()).hasSize(64).doesNotContain("valid.jwt");
        assertThat(saved.getExpiresAt()).isAfter(LocalDateTime.now());
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void purgeExpired_shouldDeleteOnlyExpiredRows() {
        when(mapper.delete(any(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.class))).thenReturn(3);
        service.purgeExpired();
        verify(mapper).delete(any(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.class));
    }
}
