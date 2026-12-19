package org.example.aispringboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 已退出的 Token（只保存 SHA-256 摘要，不保存明文）。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("revoked_token")
public class RevokedToken {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String tokenHash;

    private LocalDateTime expiresAt;

    private LocalDateTime createdAt;
}
