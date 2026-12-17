package org.example.aispringboot.service.convert;

import org.example.aispringboot.DTO.command.UserRegisterCommandDTO;
import org.example.aispringboot.DTO.response.UserLoginResponseDTO;
import org.example.aispringboot.entity.User;
import org.example.aispringboot.enumClass.UserStatus;
import org.example.aispringboot.enumClass.UserType;

import java.time.LocalDateTime;

public class UserConvert {

    /**
     * 用户实体转换为详情响应DTO
     * @param user 用户实体
     * @return 用户详情响应DTO
     */
    public static UserLoginResponseDTO.UserDetailResponseDTO entityToDetailResponse(User user) {
        return UserLoginResponseDTO.UserDetailResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .phone(user.getPhone())
                .gender(user.getGender())
                .genderDisplayName(getGenderDisplayName(user.getGender()))
                .birthday(user.getBirthday())
                .userType(user.getUserType())
                .userTypeDisplayName(getUserTypeDisplayName(user.getUserType()))
                .status(user.getStatus())
                .statusDisplayName(getStatusDisplayName(user.getStatus()))
                .displayName(user.getDisplayName())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    /**
     * 构建登录响应DTO
     * @param token JWT令牌
     * @param userInfo 用户信息
     * @return 登录响应DTO
     */
    public static UserLoginResponseDTO buildLoginResponse(String token, UserLoginResponseDTO.UserDetailResponseDTO userInfo) {
        return UserLoginResponseDTO.builder()
                .userInfo(userInfo)
                .token(token)
                .roleType(userInfo.getUserType().toString())
                .build();
    }

    public static User registerCommandEntity(UserRegisterCommandDTO commandDTO, String encodedPassword) {
        return User.builder()
                .username(commandDTO.getUsername())
                .email(commandDTO.getEmail())
                .birthday(commandDTO.getBirthday())
                .nickname(commandDTO.getNickname())
                .phone(commandDTO.getPhone())
                .password(encodedPassword)
                .gender(commandDTO.getGender())
                // 注册一律为普通用户，忽略任何外部传入的用户类型，防止提权注册管理员
                .userType(UserType.USER.getCode())
                .status(UserStatus.NORMAL.getCode())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * 获取性别显示名称
     * @param gender 性别代码
     * @return 性别显示名称
     */
    private static String getGenderDisplayName(Integer gender) {
        if (gender == null) {
            return "未知";
        }
        switch (gender) {
            case 1:
                return "男";
            case 2:
                return "女";
            default:
                return "未知";
        }
    }

    /**
     * 获取用户类型显示名称
     * @param userType 用户类型代码
     * @return 用户类型显示名称
     */
    private static String getUserTypeDisplayName(Integer userType) {
        if (userType == null) {
            return "未知";
        }
        try {
            return UserType.fromCode(userType).getDescription();
        } catch (IllegalArgumentException e) {
            return "未知";
        }
    }

    /**
     * 获取用户状态显示名称
     * @param status 状态代码
     * @return 状态显示名称
     */
    private static String getStatusDisplayName(Integer status) {
        if (status == null) {
            return "未知";
        }
        try {
            return UserStatus.fromCode(status).getDescription();
        } catch (IllegalArgumentException e) {
            return "未知";
        }
    }
}
