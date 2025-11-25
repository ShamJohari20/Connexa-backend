package com.connexa.sj.service;


import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.connexa.sj.dto.chat.ChatMessageDto;
import com.connexa.sj.entity.MessageEntity;
import com.connexa.sj.mapper.ChatMapper;
import com.connexa.sj.repository.MessageRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ChatService {
    private final MessageRepository messageRepository;

    public ChatMessageDto saveMessage(ChatMessageDto dto) {
        MessageEntity e = MessageEntity.builder()
                .senderId(dto.getSenderId())
                .receiverId(dto.getReceiverId())
                .text(dto.getText())
                .timestamp(LocalDateTime.now())
                .build();
        MessageEntity saved = messageRepository.save(e);
        return ChatMapper.toDto(saved);
    }

    public List<ChatMessageDto> getHistory(Long u1, Long u2) {
        return messageRepository.findChatHistory(u1, u2)
                .stream().map(ChatMapper::toDto).collect(Collectors.toList());
    }
}
