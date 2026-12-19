package org.example.aispringboot.DTO.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 注销当前账号的确认参数
 */
@Data
public class AccountDeleteCommandDTO {

    @NotBlank(message = "请输入当前密码")
    @Size(max = 50, message = "密码长度不能超过50个字符")
    private String password;

    @NotBlank(message = "请输入注销确认文字")
    private String confirmText;
}
