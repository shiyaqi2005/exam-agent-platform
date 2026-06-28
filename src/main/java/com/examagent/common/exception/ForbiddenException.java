package com.examagent.common.exception;

public class ForbiddenException extends AppException {

    public ForbiddenException(String module, String reason) {
        super("FORBIDDEN", module, reason);
    }
}
