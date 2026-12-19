package org.example.aispringboot.controller;

import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.example.aispringboot.DTO.command.AccountDeleteCommandDTO;
import org.example.aispringboot.DTO.command.UserLoginCommandDTO;
import org.example.aispringboot.DTO.command.UserRegisterCommandDTO;
import org.example.aispringboot.DTO.response.UserLoginResponseDTO;
import org.example.aispringboot.common.Result;
import org.example.aispringboot.service.TokenBlacklistService;
import org.example.aispringboot.service.UserPrivacyService;
import org.example.aispringboot.service.UserService;
import org.example.aispringboot.util.JwtTokenUtil;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class User {
    @Resource
    private UserService userService;
    @Resource
    private TokenBlacklistService tokenBlacklistService;
    @Resource
    private UserPrivacyService userPrivacyService;

    //用户登录接口
    //@Valid @RequestBody 校验请求体是否符合要求
    @PostMapping("/login")
    public Result<UserLoginResponseDTO> login(@Valid @RequestBody UserLoginCommandDTO commandDTO) {
        //调用服务层方法登录
        UserLoginResponseDTO result = userService.login(commandDTO);
        return Result.ok(result);
    }
    //用户注册接口
    @PostMapping("/add")
    public Result<UserLoginResponseDTO.UserDetailResponseDTO> register(@Valid @RequestBody UserRegisterCommandDTO commandDTO) {
        //调用服务层方法注册
        UserLoginResponseDTO.UserDetailResponseDTO result = userService.register(commandDTO);
        return Result.ok(result);
    }
    //获取用户详情接口
    @GetMapping("/current")
    public Result<UserLoginResponseDTO.UserDetailResponseDTO> getCurrentUser() {
        // 第一个问题 是如何从token中获取（解析）当前登录用户的id？
        String token = JwtTokenUtil.getCurrentToken();
        DecodedJWT jwt = JwtTokenUtil.verifyToken(token);
        Long userId = jwt.getClaim("userId").asLong();
        UserLoginResponseDTO.UserDetailResponseDTO result = userService.getUserById(userId);
        return Result.ok(result);
    }

    //退出登录接口：将当前 token 加入黑名单，之后该 token 不能再访问接口
    @PostMapping("/logout")
    public Result<Void> logout() {
        String token = JwtTokenUtil.getCurrentToken();
        tokenBlacklistService.revoke(token);
        return Result.ok();
    }

    /**
     * 导出当前用户的全部个人数据（JSON，不含密码哈希）。
     */
    @GetMapping("/me/export")
    public Result<Map<String, Object>> exportMyData() {
        return Result.ok(userPrivacyService.exportMyData(currentUserId()));
    }

    /**
     * 注销当前账号：必须再次输入当前密码并输入确认文字。
     */
    @DeleteMapping("/me")
    public Result<Void> deleteMyAccount(@Valid @RequestBody AccountDeleteCommandDTO commandDTO) {
        String token = JwtTokenUtil.getCurrentToken();
        Long userId = currentUserId();
        userPrivacyService.deleteMyAccount(userId, commandDTO.getPassword(), commandDTO.getConfirmText());
        tokenBlacklistService.revoke(token);
        return Result.ok();
    }

    private Long currentUserId() {
        DecodedJWT jwt = JwtTokenUtil.verifyToken(JwtTokenUtil.getCurrentToken());
        return jwt.getClaim("userId").asLong();
    }
}
