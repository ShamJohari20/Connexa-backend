package com.connexa.sj.mapper;


import com.connexa.sj.dto.chat.ChatMessageDto;
import com.connexa.sj.entity.MessageEntity;

public final class ChatMapper {
    public static ChatMessageDto toDto(MessageEntity e) {
        if (e == null) return null;
        ChatMessageDto d = new ChatMessageDto();
        d.setSenderId(e.getSenderId());
        d.setReceiverId(e.getReceiverId());
        d.setText(e.getText());
        d.setTimestamp(e.getTimestamp());
        return d;
    }
}
