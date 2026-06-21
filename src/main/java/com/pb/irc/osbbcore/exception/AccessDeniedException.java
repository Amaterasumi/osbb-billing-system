package com.pb.irc.osbbcore.exception;

import com.pb.irc.osbbcore.dto.error.ErrorCode;
import lombok.Getter;

@Getter
public class AccessDeniedException extends RuntimeException {
    private final String errorCode = ErrorCode.FORBIDDEN.getCode();

    public AccessDeniedException() {
        super(ErrorCode.FORBIDDEN.getMessage());
    }
}
