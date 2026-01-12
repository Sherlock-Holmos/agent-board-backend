package com.holmes.provider8203.dto.request;

import lombok.Data;

@Data
public class UserUpdateRequest {
    private Long id;

    private String name;
    private String email;
    private String phone;
}
