package com.connexa.sj.mapper;


import com.connexa.sj.dto.user.UserDto;
import com.connexa.sj.entity.UserEntity;

public final class UserMapper {
    public static UserDto toDto(UserEntity e) {
        if (e == null) return null;
        return new UserDto(e.getId(), e.getName(), e.getEmail());
    }
}
