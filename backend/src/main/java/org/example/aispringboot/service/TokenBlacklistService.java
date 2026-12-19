package org.example.aispringboot.service;

import cn.hutool.crypto.digest.DigestUtil;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.aispringboot.entity.RevokedToken;
import org.example.aispringboot.mapper.RevokedTokenMapper;
import org.example.aispringboot.util.JwtTokenUtil;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * 退出登录 Token 黑名单（落库，重启后仍然有效，也支持多实例共享）。
 *
 * <p>库里只保存 token 的 SHA-256 摘要和过期时间；过期记录由定时任务清理。</p>
 */
@Slf4j
@Service
public class TokenBlacklistService {

    @Resource
    private RevokedTokenMapper revokedTokenMapper;

    /**
     * 将有效 token 加入黑名单。使用 INSERT IGNORE 的等价方式处理重复退出。
     */
    public void revoke(String token) {
        if (!StringUtils.hasText(token)) {
            return;
        }
        DecodedJWT jwt;
        try {
            jwt = JwtTokenUtil.verifyToken(token);
        } catch (JWTVerificationException e) {
            // 无效/已过期的 token 本身就无法通过认证，不需要写入黑名单
            return;
        }
        Date expiresAt = jwt.getExpiresAt();
        LocalDateTime expireTime = expiresAt == null
                ? LocalDateTime.now().plusDays(1)
                : LocalDateTime.ofInstant(expiresAt.toInstant(), ZoneId.systemDefault());

        RevokedToken record = RevokedToken.builder()
                .tokenHash(DigestUtil.sha256Hex(token))
                .expiresAt(expireTime)
                .createdAt(LocalDateTime.now())
                .build();
        try {
            revokedTokenMapper.insert(record);
        } catch (DuplicateKeyException ignored) {
            // 同一个 token 重复退出：幂等处理
        }
    }

    /**
     * token 是否处于黑名单中（只认尚未过期的记录）。
     */
    public boolean isBlacklisted(String token) {
        if (!StringUtils.hasText(token)) {
            return false;
        }
        LambdaQueryWrapper<RevokedToken> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RevokedToken::getTokenHash, DigestUtil.sha256Hex(token))
                .gt(RevokedToken::getExpiresAt, LocalDateTime.now());
        return revokedTokenMapper.selectCount(wrapper) > 0;
    }

    /**
     * 定时清理自然过期的黑名单记录，避免表无限增长。
     */
    @Scheduled(fixedDelay = 3600_000L, initialDelay = 60_000L)
    public void purgeExpired() {
        LambdaQueryWrapper<RevokedToken> wrapper = new LambdaQueryWrapper<>();
        wrapper.le(RevokedToken::getExpiresAt, LocalDateTime.now());
        int removed = revokedTokenMapper.delete(wrapper);
        if (removed > 0) {
            log.info("已清理 {} 条过期的 token 黑名单记录", removed);
        }
    }
}
