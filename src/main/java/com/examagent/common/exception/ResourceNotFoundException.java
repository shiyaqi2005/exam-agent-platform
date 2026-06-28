package com.examagent.common.exception;

public class ResourceNotFoundException extends AppException {

    public ResourceNotFoundException(String module, String reason) {
        super("NOT_FOUND", module, reason);
    }
}
