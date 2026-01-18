package com.holmes.provider8201.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserLoginRequest {
    @NotBlank(message = "用户名/邮箱不能为空")
    private String name;

    @NotBlank(message = "密码不能为空")
    private String password;
}
