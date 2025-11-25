package com.connexa.sj.service;


import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.connexa.sj.dto.auth.SignupRequest;
import com.connexa.sj.dto.user.UserDto;
import com.connexa.sj.entity.UserEntity;
import com.connexa.sj.exception.ResourceNotFoundException;
import com.connexa.sj.mapper.UserMapper;
import com.connexa.sj.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserDto signup(SignupRequest req) {
        var exists = userRepository.findByEmail(req.getEmail());
        if (exists.isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }
        UserEntity e = UserEntity.builder()
                .name(req.getName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .build();
        UserEntity saved = userRepository.save(e);
        return UserMapper.toDto(saved);
    }

    public UserDto findById(Long id) {
        return userRepository.findById(id)
            .map(UserMapper::toDto)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }

    public List<UserDto> listAll() {
        return userRepository.findAll().stream().map(UserMapper::toDto).collect(Collectors.toList());
    }
}
