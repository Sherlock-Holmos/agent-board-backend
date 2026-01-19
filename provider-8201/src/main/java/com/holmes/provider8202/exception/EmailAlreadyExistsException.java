package com.holmes.provider8201.exception;

import lombok.Getter; /**
 * 邮箱已存在异常
 */
@Getter
public class EmailAlreadyExistsException extends BusinessException {

    public EmailAlreadyExistsException(String email) {
        super(
                "EMAIL_ALREADY_EXISTS",
                String.format("邮箱地址 '%s' 已被注册", email),
                409  // 409 Conflict 更合适
        );
    }
}
