package com.holmes.provider8201.dto.request;

import lombok.Data;

@Data
public class UserUpdateRequest {
    private Long id;

    private String name;
    private String email;
    private String phone;
}
