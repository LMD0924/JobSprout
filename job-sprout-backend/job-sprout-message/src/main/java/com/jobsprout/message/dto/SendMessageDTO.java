package com.jobsprout.message.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** 发送聊天消息请求。 */
@Data
public class SendMessageDTO {
    @NotBlank(message = "消息内容不能为空")
    private String content;

    private String type = "text";

    /** 引用（回复）的消息ID，可选。 */
    private Long replyTo;
}
