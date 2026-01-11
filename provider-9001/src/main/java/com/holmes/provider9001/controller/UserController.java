package com.holmes.provider9001.controller;

import com.holmes.provider9001.dto.request.UserCreateRequest;
import com.holmes.provider9001.dto.request.UserLoginRequest;
import com.holmes.provider9001.dto.request.UserUpdateRequest;
import com.holmes.provider9001.dto.response.UserDTO;
import com.holmes.provider9001.dto.response.UserLoginResponse;
import com.holmes.provider9001.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final DiscoveryClient discoveryClient;
    private final UserService userService;

    // 服务发现端点（保持不变）
    // http://localhost:9001/users/discovery
    @GetMapping("/discovery")
    public String getDiscoveryInfo() {
        List<String> services = discoveryClient.getServices();
        System.out.println("***** Registered services: " + services);

        List<ServiceInstance> instances = discoveryClient.getInstances("provider-9001");
        for (ServiceInstance instance : instances) {
            System.out.println(instance.getServiceId() + ", " + instance.getHost() + ", "
                    + instance.getPort() + ", " + instance.getUri());
        }
        return "Registered services: " + services + " | Current instance: " + instances;
    }

    // 用户注册 - 创建用户资源
    // http://localhost:9001/users
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Result<UserDTO> createUser(@Valid @RequestBody UserCreateRequest request) {
        UserDTO userDTO = userService.createUser(request);
        return Result.success("用户注册成功", userDTO);
    }

    // 根据ID获取用户信息
    // http://localhost:9001/users/{id}
    @GetMapping("/{id}")
    public Result<UserDTO> getUserById(@PathVariable("id") Long id) {
        UserDTO userDTO = userService.getUserById(id);
        return Result.success(userDTO);
    }

    // 用户登录
    // http://localhost:9001/users/login
    @PostMapping("/login")
    public Result<UserLoginResponse> login(@Valid @RequestBody UserLoginRequest request) {
        // 调用Service层进行身份验证
        UserLoginResponse loginResponse = userService.authenticateUser(request);
        return Result.success("登录成功", loginResponse);
    }

    // 获取当前用户信息（需要认证）
    // http://localhost:9001/users/me
    @GetMapping("/me")
    public Result<UserDTO> getCurrentUserInfo(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        // 在实际项目中，这里会从JWT token或SecurityContext中获取当前用户ID
        // 此处为示例逻辑，你需要根据实际认证方案进行调整
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Result.error(401, "未提供有效的认证信息");
        }

        // 模拟从token中解析用户ID（实际项目应使用JWT解析等机制）
        Long currentUserId = extractUserIdFromToken(authHeader.substring(7));
        UserDTO currentUser = userService.getUserById(currentUserId);

        return Result.success(currentUser);
    }

    // 更新用户信息
    // http://localhost:9001/users
    @PutMapping
    public Result<UserDTO> updateUserInfo(@Valid @RequestBody UserUpdateRequest request,
                                          @RequestHeader("Authorization") String authHeader) {
        // 获取当前用户ID（从认证信息中）
        Long currentUserId = extractUserIdFromToken(authHeader.substring(7));

        UserDTO updatedUser = userService.updateUser(request);
        return Result.success("用户信息更新成功", updatedUser);
    }

    // 辅助方法：从token中提取用户ID（需要根据你的JWT实现进行调整）
    //
    private Long extractUserIdFromToken(String token) {
        // 这里是示例实现，实际应该使用JWT解析库来解析token并获取用户ID
        try {
            // 示例：假设token包含用户ID信息
            // 实际项目中应使用JwtUtil等工具类解析
            return 1L; // 返回示例用户ID
        } catch (Exception e) {
            throw new RuntimeException("无效的认证token");
        }
    }

    // 删除用户（扩展功能）
    // http://localhost:9001/users/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Result<Void> deleteUser(@PathVariable("id") Long id,
                                   @RequestHeader("Authorization") String authHeader) {
        Long currentUserId = extractUserIdFromToken(authHeader.substring(7));

        // 权限检查：只能删除自己的账户或管理员权限
        if (!currentUserId.equals(id)) {
            return Result.error(403, "无权删除其他用户");
        }

        userService.deleteUserById(id);
        return Result.success("用户删除成功", null);
    }
}