package com.holmes.provider8202.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserEntity {
    private Long id;

    private String name;

    private String email;

    private String phone;

    private String password;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
