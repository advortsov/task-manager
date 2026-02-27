package com.advortsov.taskmanager.service;

import com.advortsov.taskmanager.dto.UserDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    UserDto createUser(UserDto userDto);

    UserDto updateUser(Long id, UserDto userDto);

    UserDto getUserById(Long id);

    Page<UserDto> getAllUsers(Pageable pageable);

    void deleteUser(Long id);
}