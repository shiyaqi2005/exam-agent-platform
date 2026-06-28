package com.examagent.common.exception;

public class UnauthorizedException extends AppException {

    public UnauthorizedException(String module, String reason) {
        super("UNAUTHORIZED", module, reason);
    }
}
