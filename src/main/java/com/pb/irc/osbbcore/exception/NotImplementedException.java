package com.pb.irc.osbbcore.exception;

import com.pb.irc.osbbcore.dto.error.ErrorCode;
import lombok.Getter;

@Getter
public class NotImplementedException extends RuntimeException {

    // Код всегда берется из энама
    private final String errorCode = ErrorCode.METHOD_NOT_IMPLEMENTED.getCode();

    // 1. Конструктор по умолчанию — берет текст напрямую из энама!
    public NotImplementedException() {
        super(ErrorCode.METHOD_NOT_IMPLEMENTED.getMessage());
    }

    // 2. Конструктор с кастомным сообщением (на случай, если дефолтного текста мало)
    public NotImplementedException(String customMessage) {
        super(customMessage);
    }
}
