package com.examagent.common.exception;

public class ConflictException extends AppException {

    public ConflictException(String module, String reason) {
        super("CONFLICT", module, reason);
    }
}
