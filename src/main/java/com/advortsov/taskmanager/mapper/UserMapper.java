package com.advortsov.taskmanager.mapper;

import com.advortsov.taskmanager.dto.UserDto;
import com.advortsov.taskmanager.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserDto toDto(User user) {
        if (user == null) {
            return null;
        }

        return UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    public User toEntity(UserDto userDto) {
        if (userDto == null) {
            return null;
        }

        User user = new User();
        user.setEmail(userDto.getEmail());
        user.setFullName(userDto.getFullName());

        return user;
    }

    public User toEntityWithId(Long id, UserDto userDto) {
        if (userDto == null) {
            return null;
        }

        User user = new User();
        user.setId(id);
        user.setEmail(userDto.getEmail());
        user.setFullName(userDto.getFullName());

        return user;
    }
}