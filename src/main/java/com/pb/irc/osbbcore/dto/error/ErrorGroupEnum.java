package com.pb.irc.osbbcore.dto.error;

/**
 * Верхньорівнева група помилки для визначення логіки поведінки фронтенду.
 */
public enum ErrorGroupEnum {
    AUTH_ERROR,
    VALIDATION_ERROR,
    BUSINESS_ERROR,
    EXTERNAL_SERVICE_ERROR,
    SYSTEM_ERROR;

    public String getCode() {
        return this.name();
    }
}
