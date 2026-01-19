package com.holmes.provider8201.dto.response;

import lombok.Data;

@Data
public class UserLoginResponse {
    private UserDTO user;
    private String token;
    private Long expiresIn;
}
