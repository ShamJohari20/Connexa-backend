package com.connexa.sj.dto.chat;


import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ChatMessageDto {
    private Long senderId;
    private Long receiverId;
    private String text;
    private LocalDateTime timestamp;
}
