package org.example.aispringboot.DTO.command;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UserRegisterCommandDTO  {
    @NotBlank(message = "用户名不能为空")//判断是否为空 用户名不能为空
    @Size(min = 3, max = 50, message = "用户名长度必须在3到50之间")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字和下划线")
    private String username;
    @NotBlank(message = "邮箱不能为空")//判断是否为空 邮箱不能为空
    @Email(message = "邮箱格式错误")
    @Size(max = 100, message = "邮箱长度必须在100以内")
    private String email;
    // 昵称选填，填写时限制长度
    @Size(max = 50, message = "昵称长度必须在50以内")
    private String nickname;
    // 手机号选填：允许空字符串，填写时校验格式
    @Pattern(regexp = "^$|^1[3456789]\\d{9}$", message = "手机号格式错误")
    private String phone;
    @NotBlank(message = "密码不能为空")//判断是否为空 密码不能为空
    @Size(min = 6, max = 20, message = "密码长度必须在6到20之间")
    private String password;
    @NotBlank(message = "确认密码不能为空")//判断是否为空 确认密码不能为空
    private String confirmPassword;

    private Integer gender;
    private LocalDate birthday;

    /** 注册时必须明确同意隐私说明 */
    @NotNull(message = "请先阅读并同意隐私说明")
    @AssertTrue(message = "请先阅读并同意隐私说明")
    private Boolean privacyAgreed;
}
