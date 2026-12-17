package org.example.aispringboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.example.aispringboot.DTO.command.UserLoginCommandDTO;
import org.example.aispringboot.DTO.command.UserRegisterCommandDTO;
import org.example.aispringboot.DTO.response.UserLoginResponseDTO;
import org.example.aispringboot.common.ResultCode;
import org.example.aispringboot.entity.User;
import org.example.aispringboot.enumClass.UserType;
import org.example.aispringboot.exception.BusinessException;
import org.example.aispringboot.mapper.UserMapper;
import org.example.aispringboot.service.convert.UserConvert;
import org.example.aispringboot.util.JwtTokenUtil;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Resource
    private UserMapper userMapper;

    private final BCryptPasswordEncoder passwordEncoder  = new BCryptPasswordEncoder();

    public UserLoginResponseDTO login(UserLoginCommandDTO commandDTO) {
        // 构建查询器（条件）
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, commandDTO.getUsername())
                .or()
                .eq(User::getEmail, commandDTO.getUsername());
        //调用MP API查询
        User user = userMapper.selectOne(queryWrapper);
        // 校验用户是否存在
        if(user == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR.getCode(), "用户不存在", null);
        }
        // 校验密码
        String inputPassword = commandDTO.getPassword().trim();
        if(!passwordEncoder.matches(inputPassword, user.getPassword())) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR.getCode(), "密码错误", null);
        }
        //检查用户状态是否正常
        if(!user.isActive()) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR.getCode(), "用户已被禁用，请联系管理员 ", null);
        }

        // 生成JWT token
        String token = JwtTokenUtil.getToken(user.getId(), user.getUsername(), user.getUserType());
        // 用户实体转换为详情DTO
        UserLoginResponseDTO.UserDetailResponseDTO userInfo = UserConvert.entityToDetailResponse(user);
        // 构建登录响应并返回
        UserLoginResponseDTO loginResponse = UserConvert.buildLoginResponse(token, userInfo);
        return loginResponse;

    }

    public UserLoginResponseDTO.UserDetailResponseDTO register(UserRegisterCommandDTO commandDTO) {
        // 校验密码是否一致
        if(!commandDTO.getPassword().equals(commandDTO.getConfirmPassword())) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR.getCode(), "两次密码输入不一致", null);
        }

        // 校验用户名或邮箱是否已存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, commandDTO.getUsername())
                .or()
                .eq(User::getEmail, commandDTO.getEmail());
        User existingUser = userMapper.selectOne(queryWrapper);
        if(existingUser != null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR.getCode(), "用户名或邮箱已存在", null);
        }

        // 注册一律创建普通用户（管理员账号只能由数据库脚本或后台超管创建），
        // 用户类型在 UserConvert 中强制写为 UserType.USER，忽略请求体中的任何 userType 值。
        // 创建用户 （密码加密 和 校验密码是否符合要求）
        String password = commandDTO.getPassword().trim();
        String encodedPassword = passwordEncoder.encode(password);
        // 转换为实体
        User user = UserConvert.registerCommandEntity(commandDTO, encodedPassword);
        // 插入数据库
        userMapper.insert(user);
        // 转换为详情响应DTO
        return UserConvert.entityToDetailResponse(user);
    }

    public UserLoginResponseDTO.UserDetailResponseDTO getCurrentUser() {
        // 第一步 从token中获取userId
        return null;
    }

    public UserLoginResponseDTO.UserDetailResponseDTO getUserById(Long userId) {
        User user = userMapper.selectById(userId);
        if(user == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR.getCode(), "用户不存在", null);
        }
        return UserConvert.entityToDetailResponse(user);
    }
}
