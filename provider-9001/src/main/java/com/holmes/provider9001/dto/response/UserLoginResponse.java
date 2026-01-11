package com.holmes.provider9001.dto.response;

import lombok.Data;

@Data
public class UserLoginResponse {
    private UserDTO user;
    private String token;
    private Long expiresIn;
}
