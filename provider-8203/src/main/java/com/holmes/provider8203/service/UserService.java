package com.holmes.provider8203.service;

import com.holmes.provider8203.dto.request.UserCreateRequest;
import com.holmes.provider8203.dto.request.UserLoginRequest;
import com.holmes.provider8203.dto.request.UserUpdateRequest;
import com.holmes.provider8203.dto.response.UserDTO;
import com.holmes.provider8203.dto.response.UserLoginResponse;

import java.util.List;

public interface UserService {
    UserDTO createUser(UserCreateRequest userCreateRequest);

    UserDTO getUserById(Long id);

    List<UserDTO> getAllUsers();

    UserLoginResponse authenticateUser(UserLoginRequest request);

    UserDTO updateUser(UserUpdateRequest request);

    void deleteUserById(Long id);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);
}
