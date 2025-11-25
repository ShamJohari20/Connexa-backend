package com.connexa.sj.websocket;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.connexa.sj.dto.chat.ChatMessageDto;
import com.connexa.sj.service.ChatService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ChatController {
    private static final Logger log = LoggerFactory.getLogger(ChatController.class);
    private final SimpMessagingTemplate template;
    private final ChatService chatService;

    @MessageMapping("/send")
    public void onReceive(ChatMessageDto dto) {
        // Save to DB
        var saved = chatService.saveMessage(dto);
        // compute chatId (deterministic)
        String chatId = makeChatId(dto.getSenderId(), dto.getReceiverId());
        // broadcast to topic
        template.convertAndSend("/topic/chats/" + chatId, saved);
        log.debug("Broadcasted message to topic /topic/chats/{} (sender={})", chatId, dto.getSenderId());
    }

    private String makeChatId(Long a, Long b) {
        return (a < b) ? a + "_" + b : b + "_" + a;
    }
}
