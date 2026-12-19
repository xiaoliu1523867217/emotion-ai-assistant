package org.example.aispringboot.DTO.command;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 纯单元测试：验证注册参数校验规则，不启动 Spring 容器。
 */
class UserRegisterCommandDTOTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private UserRegisterCommandDTO validDTO() {
        UserRegisterCommandDTO dto = new UserRegisterCommandDTO();
        dto.setUsername("test_user");
        dto.setEmail("test@example.com");
        dto.setPassword("123456");
        dto.setConfirmPassword("123456");
        dto.setPrivacyAgreed(true);
        return dto;
    }

    private Set<String> messages(UserRegisterCommandDTO dto) {
        return validator.validate(dto).stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toSet());
    }

    @Test
    void validDTO_shouldPass() {
        assertThat(messages(validDTO())).isEmpty();
    }

    @Test
    void blankUsername_shouldFail() {
        UserRegisterCommandDTO dto = validDTO();
        dto.setUsername("");
        assertThat(messages(dto)).contains("用户名不能为空");
    }

    @Test
    void invalidUsernameChars_shouldFail() {
        UserRegisterCommandDTO dto = validDTO();
        dto.setUsername("用户@名");
        assertThat(messages(dto)).contains("用户名只能包含字母、数字和下划线");
    }

    @Test
    void invalidEmail_shouldFail() {
        UserRegisterCommandDTO dto = validDTO();
        dto.setEmail("not-an-email");
        assertThat(messages(dto)).contains("邮箱格式错误");
    }

    @Test
    void shortPassword_shouldFail() {
        UserRegisterCommandDTO dto = validDTO();
        dto.setPassword("123");
        dto.setConfirmPassword("123");
        assertThat(messages(dto)).contains("密码长度必须在6到20之间");
    }

    @Test
    void blankConfirmPassword_shouldFail() {
        UserRegisterCommandDTO dto = validDTO();
        dto.setConfirmPassword("");
        assertThat(messages(dto)).contains("确认密码不能为空");
    }

    @Test
    void invalidPhone_shouldFail() {
        UserRegisterCommandDTO dto = validDTO();
        dto.setPhone("123");
        assertThat(messages(dto)).contains("手机号格式错误");
    }

    @Test
    void emptyPhone_shouldPass() {
        UserRegisterCommandDTO dto = validDTO();
        dto.setPhone("");
        assertThat(messages(dto)).isEmpty();
    }

    @Test
    void missingPrivacyAgreement_shouldFail() {
        UserRegisterCommandDTO dto = validDTO();
        dto.setPrivacyAgreed(null);
        assertThat(messages(dto)).contains("请先阅读并同意隐私说明");
    }

    @Test
    void refusedPrivacyAgreement_shouldFail() {
        UserRegisterCommandDTO dto = validDTO();
        dto.setPrivacyAgreed(false);
        assertThat(messages(dto)).contains("请先阅读并同意隐私说明");
    }
}
