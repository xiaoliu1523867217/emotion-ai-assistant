package org.example.aispringboot.util;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.aispringboot.DTO.response.UserLoginResponseDTO;
import org.example.aispringboot.common.ResultCode;
import org.example.aispringboot.config.JwtConfig;
import org.example.aispringboot.config.SecurityConfig;
import org.example.aispringboot.enumClass.UserStatus;
import org.example.aispringboot.exception.BusinessException;
import org.example.aispringboot.service.TokenBlacklistService;
import org.example.aispringboot.service.UserService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

// JWT认证过滤器extends OncePerRequestFilter ，确保每个请求只被一次处理
// OncePerRequestFilter 是一个抽象类，需要对他重写doFilterInternal方法
public class JwtAuthticationFilter extends OncePerRequestFilter {
    @Resource
    private UserService userService;
    @Resource
    private TokenBlacklistService tokenBlacklistService;
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String requestUri = request.getRequestURI();
        // 如果是公共路径，直接放行
        return SecurityConfig.isPublicPATH(requestUri);
    }

    @Override
    // 固定写法
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {
        // 1.提取 JWT token  （token值）
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        // 已退出登录的 token 不再放行
        if (StringUtils.hasText(token) && tokenBlacklistService.isBlacklisted(token)) {
            cleanSecurityContext();
            ResponseUtil.writeError(response, ResultCode.TOKEN_LOGGED);
            return;
        }
        if (StringUtils.hasText(token)) {
            // 2.验证token并获取用户信息（过期/非法 token 统一转成 401 JSON，避免抛出到容器变成 500）
            JwtTokenUtil.TokenVerificationResult validationResult;
            try {
                validationResult = JwtTokenUtil.validateToken(token);
            } catch (TokenExpiredException e) {
                cleanSecurityContext();
                ResponseUtil.writeError(response, ResultCode.TOKEN_EXPIRED);
                return;
            } catch (JWTVerificationException e) {
                cleanSecurityContext();
                ResponseUtil.writeError(response, ResultCode.TOKEN_INVALID);
                return;
            }
            if (validationResult != null && validationResult.isValid()) {
                // 3.查询用户信息验证用户的状态 （token状态）
                UserLoginResponseDTO.UserDetailResponseDTO user;
                try {
                    user = userService.getUserById(validationResult.getUserId());
                } catch (BusinessException e) {
                    // 用户已被删除：token 视为失效
                    cleanSecurityContext();
                    ResponseUtil.writeError(response, ResultCode.TOKEN_INVALID);
                    return;
                }
                if (user != null && UserStatus.NORMAL.getCode().equals(user.getStatus())) {
                    // 4.创建Spring Security认证对象
                    List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                            new SimpleGrantedAuthority("ROLE_" + validationResult.getRoleType())
                    );
                    // 5.创建UsernamePasswordAuthenticationToken对象
                    UsernamePasswordAuthenticationToken authcation = new UsernamePasswordAuthenticationToken(
                            validationResult.getUsername(),
                            null,
                            authorities
                    );
                    // 6.设置认证信息到Spring Security上下文
                    SecurityContextHolder.getContext().setAuthentication(authcation);
                    // 7.将token存储到请求的属性中（与 JwtTokenUtil.getCurrentToken 读取的 key 保持一致）
                    request.setAttribute("jwtToken", token);
                } else {
                    cleanSecurityContext();
                    ResponseUtil.writeError(response, ResultCode.TOKEN_ACCESS_FORBIDDEN);
                }
            } else {
                // 清理上下文
                cleanSecurityContext();
                ResponseUtil.writeError(response, ResultCode.TOKEN_INVALID);
                return;
            }
        } else {
            // 清理上下文
            cleanSecurityContext();
            ResponseUtil.writeError(response, ResultCode.ACCESS_UNAUTHORIZED);
            return;
        }
        // 继续过滤器链
        chain.doFilter(request, response);
    }
    private void cleanSecurityContext() {
        SecurityContextHolder.clearContext();
    }
}
