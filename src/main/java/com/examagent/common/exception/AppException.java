package com.examagent.common.exception;

import lombok.Getter;

@Getter
public class AppException extends RuntimeException {

    private final String code;
    private final String module;
    private final String reason;

    public AppException(String code, String module, String reason) {
        super("%s: %s".formatted(module, reason));
        this.code = code;
        this.module = module;
        this.reason = reason;
    }
}
