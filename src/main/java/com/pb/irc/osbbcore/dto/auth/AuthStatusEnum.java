package com.pb.irc.osbbcore.dto.auth;

/**
 * Статус авторизаційної сесії користувача.
 */
public enum AuthStatusEnum {
    AUTHORIZED,
    LOGGED_OUT;

    public String getCode() {
        return this.name();
    }
}
