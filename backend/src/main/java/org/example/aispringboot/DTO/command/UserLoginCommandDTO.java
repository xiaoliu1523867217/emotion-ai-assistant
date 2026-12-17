package org.example.aispringboot.DTO.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserLoginCommandDTO {
    @NotBlank(message = "用户名或邮箱不能为空")
    @Size( max = 100, message = "用户名或邮箱最大长度不能超过100")
    private String username;
    @NotBlank(message = "密码不能为空")
    @Size( max = 50,min = 6, message = "密码最大长度不能超过50，最小长度不能小于6")
    private String password;
}
