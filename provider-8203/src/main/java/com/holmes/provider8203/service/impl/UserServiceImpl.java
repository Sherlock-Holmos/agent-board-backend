package com.holmes.provider8203.service.impl;

import com.holmes.provider8203.dto.request.UserCreateRequest;
import com.holmes.provider8203.dto.request.UserLoginRequest;
import com.holmes.provider8203.dto.request.UserUpdateRequest;
import com.holmes.provider8203.dto.response.UserDTO;
import com.holmes.provider8203.dto.response.UserLoginResponse;
import com.holmes.provider8203.entity.UserEntity;
import com.holmes.provider8203.exception.EmailAlreadyExistsException;
import com.holmes.provider8203.mapper.UserMapper;
import com.holmes.provider8203.service.UserService;
import com.holmes.provider8203.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    //注册用户模块
    @Override
    @Transactional
   public UserDTO createUser(UserCreateRequest request) {
        // 检查邮箱是否已存在
        if (userMapper.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(request.getEmail());
        }

        UserEntity user = new UserEntity();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());

        // 密码加密存储
        user.setPassword(DigestUtils.md5DigestAsHex(request.getPassword().getBytes(StandardCharsets.UTF_8)));

        // 设置创建和更新时间
        LocalDateTime createTime = LocalDateTime.now();
        user.setCreateTime(createTime);
        user.setUpdateTime(createTime);

        userMapper.insert(user);
        return convertToDTO(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO getUserById(Long id) {
        UserEntity user = userMapper.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return convertToDTO(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {
        return userMapper.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserLoginResponse authenticateUser(UserLoginRequest request) {
        // 根据邮箱或用户名查找用户
        UserEntity user = userMapper.findByEmailOrName(request.getName())
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 验证密码
        String encryptedPassword = DigestUtils.md5DigestAsHex(request.getPassword().getBytes(StandardCharsets.UTF_8));
        if (!user.getPassword().equals(encryptedPassword)) {
            throw new RuntimeException("密码错误");
        }

        // 生成登录响应（这里可以加入JWT token生成逻辑）
        UserLoginResponse response = new UserLoginResponse();
        response.setUser(convertToDTO(user));
        response.setToken(generateToken(user));
        response.setExpiresIn(3600L);

        return response;
    }

    //修改用户信息模块
    @Override
    @Transactional
    public UserDTO updateUser(UserUpdateRequest request) {
        UserEntity user = userMapper.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 更新用户信息
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());

        userMapper.update(user);
        return convertToDTO(user);
    }

    //注销用户模块
    @Override
    @Transactional
    public void deleteUserById(Long id) {
        if (!userMapper.existsById(id)) {
            throw new RuntimeException("用户不存在");
        }
        userMapper.deleteById(id);
    }

    //验证用户信息模块
    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userMapper.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByPhone(String phone) {
        return userMapper.existsByPhone(phone);
    }

    private UserDTO convertToDTO(UserEntity user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setCreateTime(user.getCreateTime());
        dto.setUpdateTime(user.getUpdateTime());
        return dto;
    }

    private String generateToken(UserEntity user) {
        return jwtUtil.generateToken(user.getId(), user.getName());
    }
}