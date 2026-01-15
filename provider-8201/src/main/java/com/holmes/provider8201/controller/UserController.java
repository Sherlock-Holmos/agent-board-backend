package com.holmes.provider8201.controller;

import com.holmes.provider8201.dto.request.UserCreateRequest;
import com.holmes.provider8201.dto.request.UserLoginRequest;
import com.holmes.provider8201.dto.request.UserUpdateRequest;
import com.holmes.provider8201.dto.response.ApiResponse;
import com.holmes.provider8201.dto.response.UserDTO;
import com.holmes.provider8201.dto.response.UserLoginResponse;
import com.holmes.provider8201.service.UserService;
import com.holmes.provider8201.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class UserController {
    //端口测试模块
    @Value("${server.port}")
    private String port;

    @GetMapping("/test")
    public String test() {
        return "Response from TODO-SERVICE on port: " + port;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "UP");
        result.put("service", "TODO-SERVICE");
        result.put("port", port);
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }

    private final DiscoveryClient discoveryClient;
    private final UserService userService;
    private final HttpServletRequest request;

    // 服务发现端点（保持不变）
    // http://localhost:8201/users/discovery
    @GetMapping("/discovery")
    public String getDiscoveryInfo() {
        List<String> services = discoveryClient.getServices();
        System.out.println("***** Registered services: " + services);

        List<ServiceInstance> instances = discoveryClient.getInstances("provider-8201");
        for (ServiceInstance instance : instances) {
            System.out.println(instance.getServiceId() + ", " + instance.getHost() + ", "
                    + instance.getPort() + ", " + instance.getUri());
        }
        return "Registered services: " + services + " | Current instance: " + instances;
    }

    //用户模块
    // 用户注册 - 创建用户资源
    // http://localhost:8201/users
    @PostMapping("/register")
    public ApiResponse<UserDTO> createUser(@Valid @RequestBody UserCreateRequest request) {
        UserDTO userDTO = userService.createUser(request);
        return ApiResponse.created("用户注册成功", userDTO)
                .toBuilder()
                .path(this.request.getRequestURI())
                .build();
    }

    /**
     * 根据ID获取用户信息
     */
    @GetMapping("/id/{id}")
    public ApiResponse<UserDTO> getUserById(@PathVariable("id") Long id) {
        UserDTO userDTO = userService.getUserById(id);
        return ApiResponse.success(userDTO)
                .toBuilder()
                .path(request.getRequestURI())
                .build();
    }

    /**
     * 用户登录
     * request用户名（邮箱或name）和密码
     * response返回登录成功后的用户信息和token
     */
    @PostMapping("/login")
    public ApiResponse<UserLoginResponse> login(@Valid @RequestBody UserLoginRequest request) {
        UserLoginResponse loginResponse = userService.authenticateUser(request);
        return ApiResponse.success("登录成功", loginResponse)
                .toBuilder()
                .path(this.request.getRequestURI())
                .build();
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/me")
    public ApiResponse<UserDTO> getCurrentUserInfo(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ApiResponse.<UserDTO>error(401, "未提供有效的认证信息", "UNAUTHORIZED")
                    .toBuilder()
                    .path(request.getRequestURI())
                    .build();
        }

        Long currentUserId = extractUserIdFromToken(authHeader.substring(7));
        UserDTO currentUser = userService.getUserById(currentUserId);

        return ApiResponse.success(currentUser)
                .toBuilder()
                .path(request.getRequestURI())
                .build();
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/update")
    public ApiResponse<UserDTO> updateUserInfo(
            @Valid @RequestBody UserUpdateRequest request,
            @RequestHeader("Authorization") String authHeader) {

        Long currentUserId = extractUserIdFromToken(authHeader.substring(7));
        UserDTO updatedUser = userService.updateUser(request);

        return ApiResponse.success("用户信息更新成功", updatedUser)
                .toBuilder()
                .path(this.request.getRequestURI())
                .build();
    }

    // 注入 JwtUtil 用于Token处理
    private final JwtUtil jwtUtil;
    /**
     * 从JWT Token中提取用户ID
     */
    private Long extractUserIdFromToken(String token) {
        try {
            if (!jwtUtil.validateToken(token)) {
                throw new RuntimeException("Token已过期或无效");
            }
            return jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            throw new RuntimeException("无效的认证token: " + e.getMessage());
        }
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/delete/{id}")
    public ApiResponse<Object> deleteUser(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            HttpServletRequest request) { // 需要注入 HttpServletRequest 来获取 path

        // 1. 检查 Authorization 头是否存在且格式正确
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ApiResponse.error(401, "认证信息缺失或格式错误", "UNAUTHORIZED")
                    .toBuilder()
                    .path(request.getRequestURI())
                    .build();
        }

        // 2. 提取并验证Token
        Long currentUserId;
        try {
            String jwtToken = authHeader.substring(7); // 移除 "Bearer " 前缀
            currentUserId = extractUserIdFromToken(jwtToken);
        } catch (Exception e) { // 捕获Token解析可能出现的异常
            return ApiResponse.error(401, "无效的认证信息", "INVALID_TOKEN")
                    .toBuilder()
                    .path(request.getRequestURI())
                    .build();
        }

        // 3. 权限检查
        if (!currentUserId.equals(id)) {
            return ApiResponse.error(403, "无权删除其他用户", "FORBIDDEN")
                    .toBuilder()
                    .path(request.getRequestURI())
                    .build();
        }

        // 4. 执行删除操作
        try {
            userService.deleteUserById(id);
            return ApiResponse.success("用户删除成功", null)
                    .toBuilder()
                    .path(request.getRequestURI())
                    .build();
        } catch (Exception e) {
            // 处理删除过程中可能出现的业务异常
            return ApiResponse.error(500, "删除用户失败", "INTERNAL_ERROR")
                    .toBuilder()
                    .path(request.getRequestURI())
                    .build();
        }
    }
}