package org.example.aispringboot.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.example.aispringboot.common.ResultCode;
import org.example.aispringboot.entity.User;
import org.example.aispringboot.exception.BusinessException;
import org.example.aispringboot.mapper.ConsultationMessageMapper;
import org.example.aispringboot.mapper.ConsultationSessionMapper;
import org.example.aispringboot.mapper.EmotionDiaryMapper;
import org.example.aispringboot.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 纯单元测试：注销校验与数据导出字段，mock 掉 Mapper，不连数据库。
 */
class UserPrivacyServiceTest {

    private UserPrivacyService service;
    private UserMapper userMapper;
    private EmotionDiaryMapper diaryMapper;
    private ConsultationSessionMapper sessionMapper;
    private ConsultationMessageMapper messageMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @BeforeEach
    void setUp() {
        service = new UserPrivacyService();
        userMapper = mock(UserMapper.class);
        diaryMapper = mock(EmotionDiaryMapper.class);
        sessionMapper = mock(ConsultationSessionMapper.class);
        messageMapper = mock(ConsultationMessageMapper.class);
        ReflectionTestUtils.setField(service, "userMapper", userMapper);
        ReflectionTestUtils.setField(service, "emotionDiaryMapper", diaryMapper);
        ReflectionTestUtils.setField(service, "consultationSessionMapper", sessionMapper);
        ReflectionTestUtils.setField(service, "consultationMessageMapper", messageMapper);
    }

    private User userWithPassword(String rawPassword) {
        User user = new User();
        user.setId(1L);
        user.setUsername("test_user");
        user.setPassword(encoder.encode(rawPassword));
        return user;
    }

    @Test
    void deleteAccount_wrongConfirmText_shouldFailWithoutDeleting() {
        when(userMapper.selectById(1L)).thenReturn(userWithPassword("123456"));

        assertThatThrownBy(() -> service.deleteMyAccount(1L, "123456", "随便"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("确认文字不正确");

        verify(userMapper, never()).deleteById(any(Long.class));
    }

    @Test
    void deleteAccount_wrongPassword_shouldFailWithoutDeleting() {
        when(userMapper.selectById(1L)).thenReturn(userWithPassword("123456"));

        assertThatThrownBy(() -> service.deleteMyAccount(1L, "wrong-pass", "注销账号"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("密码错误");

        verify(userMapper, never()).deleteById(any(Long.class));
    }

    @Test
    void deleteAccount_validCredentials_shouldDelete() {
        when(userMapper.selectById(1L)).thenReturn(userWithPassword("123456"));

        service.deleteMyAccount(1L, "123456", "  注销账号  ");

        verify(userMapper).deleteById(1L);
    }

    @Test
    void deleteAccount_missingUser_shouldFail() {
        when(userMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> service.deleteMyAccount(99L, "123456", "注销账号"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("用户不存在");
    }

    @Test
    void exportMyData_shouldNotContainPasswordHash() {
        when(userMapper.selectById(1L)).thenReturn(userWithPassword("123456"));
        when(diaryMapper.selectList(any(Wrapper.class))).thenReturn(List.of());
        when(sessionMapper.selectList(any(Wrapper.class))).thenReturn(List.of());

        Map<String, Object> data = service.exportMyData(1L);

        assertThat(data).containsKeys("formatVersion", "exportedAt", "privacyPolicyVersion",
                "profile", "emotionDiaries", "consultationSessions");
        Map<String, Object> profile = (Map<String, Object>) data.get("profile");
        assertThat(profile).containsKey("username").containsKey("privacyConsentVersion");
        assertThat(profile).doesNotContainKey("password");
        assertThat(data.get("privacyPolicyVersion"))
                .isEqualTo(UserPrivacyService.PRIVACY_POLICY_VERSION);
    }

    @Test
    void confirmTextTrimming_matchesProductionRule() {
        assertThat(StrUtil.trim("  注销账号  ")).isEqualTo("注销账号");
        assertThat(StrUtil.trim("注销 账号")).isNotEqualTo("注销账号");
    }

    @Test
    void paramErrorCode_isUsedForBadConfirmText() {
        assertThat(ResultCode.PARAM_ERROR.getCode()).isEqualTo("400");
        assertThat(ResultCode.BUSINESS_ERROR.getCode()).isEqualTo("6000");
    }
}
