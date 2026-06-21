package com.pb.irc.osbbcore.dto.auth;

/**
 * Джерело банківської системи для SSO авторизації.
 */
public enum BankSystemSource {
    PRIVAT24_WEB;

    public String getCode() {
        return this.name();
    }
}