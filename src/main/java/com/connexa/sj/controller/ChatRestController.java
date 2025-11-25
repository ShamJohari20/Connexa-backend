package com.connexa.sj.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.connexa.sj.dto.chat.ChatMessageDto;
import com.connexa.sj.service.ChatService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
@CrossOrigin(origins = "${app.frontend.url}")
public class ChatRestController {
    private final ChatService chatService;

    @GetMapping("/messages")
    public List<ChatMessageDto> getMessages(@RequestParam Long u1, @RequestParam Long u2) {
        return chatService.getHistory(u1, u2);
    }

    @PostMapping("/send")
    public ChatMessageDto send(@RequestBody ChatMessageDto dto) {
        return chatService.saveMessage(dto);
    }
}
