package org.example.aispringboot.DTO.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ConsultationSessionCreateDTO {
    @Size(max = 200, message = "会话标题最多200个字符")
    private String sessionTitle;

    @NotBlank(message = "初始消息不能为空")
    @Size(max = 2000, message = "初始消息最多2000个字符")
    private String initialMessage;

    @Size(max = 2000, message = "消息内容最多2000个字符")
    private String content;

    @Size(max = 50, message = "情绪标签最多50个字符")
    private String emotionTag;
}
