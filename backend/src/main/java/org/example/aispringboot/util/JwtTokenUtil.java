package org.example.aispringboot.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import org.example.aispringboot.config.JwtConfig;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class JwtTokenUtil implements ApplicationContextAware {
    private static final String ISSUER = "mental_health_assistant";

    // 退出登录后的 token 黑名单：token -> 过期时间毫秒
    private static final Map<String, Long> TOKEN_BLACKLIST = new ConcurrentHashMap<>();

    private static ApplicationContext applicationContext;

    /**
     * 将 token 加入黑名单（退出登录时调用）
     */
    public static void blacklistToken(String token) {
        if (!StringUtils.hasText(token)) {
            return;
        }
        try {
            DecodedJWT jwt = verifyToken(token);
            Date expiresAt = jwt.getExpiresAt();
            long expireMillis = expiresAt != null ? expiresAt.getTime() : System.currentTimeMillis() + 86400000L;
            TOKEN_BLACKLIST.put(token, expireMillis);
        } catch (Exception ignored) {
            // 无法解析的 token 无需加入黑名单
        }
    }

    /**
     * 判断 token 是否已在黑名单中（过期条目会被自动清理）
     */
    public static boolean isBlacklisted(String token) {
        if (!StringUtils.hasText(token)) {
            return false;
        }
        Long expireMillis = TOKEN_BLACKLIST.get(token);
        if (expireMillis == null) {
            return false;
        }
        if (expireMillis < System.currentTimeMillis()) {
            TOKEN_BLACKLIST.remove(token);
            return false;
        }
        return true;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        JwtTokenUtil.applicationContext = applicationContext;
    }

    public static JwtConfig getJwtConfig() {
        return applicationContext.getBean(JwtConfig.class);
    }

    // 生成token的方法
    public static String getToken(Long userId, String username, Integer roleType) {
        try {
            // 从jwt配置中获取密钥、过期时间、请求头名称和令牌前缀
            JwtConfig jwtConfig = getJwtConfig();
            // 生成签名的算法
            Algorithm algorithm = Algorithm.HMAC256(jwtConfig.getSecret());
            // 生成过期时间
            Date expiration = new Date(System.currentTimeMillis() + jwtConfig.getExpiration());

            String token = JWT.create()
                    .withClaim("userId", userId)
                    .withClaim("username", username)
                    .withClaim("roleType", roleType)
                    .withExpiresAt(expiration)
                    .withIssuedAt(new Date())
                    .withIssuer(ISSUER)
                    .sign(algorithm);
            return token;
        } catch (Exception e) {
            throw new RuntimeException("生成token 失败:" + e);
        }
    }

    /**
     * 解析并校验 token（签名、过期时间、签发者）
     * 校验失败会抛 JWTVerificationException（token 过期是它的子类 TokenExpiredException）
     */
    public static DecodedJWT parseToken(String token) {
        JwtConfig jwtConfig = getJwtConfig();
        Algorithm algorithm = Algorithm.HMAC256(jwtConfig.getSecret());
        return JWT.require(algorithm)
                .withIssuer(ISSUER)
                .build()
                .verify(token);
    }

    // 从请求头中提取 JWT token
    public static String extractTokenFromRequest(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String tokenHeader = request.getHeader("token");
        if (StringUtils.hasText(tokenHeader)) {
            return tokenHeader;
        }
        return null;
    }

    //获取当前token的方法
    public static String getCurrentToken() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String token = (String) request.getAttribute("jwtToken");
            if (token != null) {
                return token;
            }
            // 从请求头中提取 token（备用方案）
            String  headertoken = extractTokenFromRequest(request);
            return headertoken;
        }
        return null;
    }

        // 验证token
        public static TokenVerificationResult validateToken(String token) {
            DecodedJWT jwt = verifyToken(token);
            Long userId = jwt.getClaim("userId").asLong();
            String username = jwt.getClaim("username").asString();

            // 角色类型验证
            Integer roleType = null;
            try {
                roleType = jwt.getClaim("roleType").asInt();
            } catch (Exception e) {
                String roleTypeStr = jwt.getClaim("roleType").asString();
                if (StringUtils.hasText(roleTypeStr)) {
                    roleType = Integer.valueOf(roleTypeStr);
                }
            }
            if (userId != null && StringUtils.hasText(username) && roleType != null) {
                return new TokenVerificationResult(userId,username, roleType, true);
            }
            return null;
        }

        // 验证token是否有效
        public static DecodedJWT verifyToken(String token) {
            if (!StringUtils.hasText(token)) {
                throw new JWTVerificationException("token 不能为空");
            }
            //token 解码
            JwtConfig jwtConfig = getJwtConfig();
            Algorithm algorithm = Algorithm.HMAC256(jwtConfig.getSecret());
            JWTVerifier verifier = JWT.require(algorithm)
                    .withIssuer(ISSUER)
                    .build();
            return verifier.verify(token);
        }

        // Token验证结果封装类
        @Getter
        public static class TokenVerificationResult {
            private  final long userId;
            private  final String username;
            private  final Integer roleType;
            private  final boolean isValid;

            public TokenVerificationResult(Long userId, String username, Integer roleType, boolean isValid) {
                this.userId = userId;
                this.username = username;
                this.roleType = roleType;
                this.isValid = isValid;
            }
        }
    }