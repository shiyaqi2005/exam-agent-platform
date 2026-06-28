package com.examagent.common.exception;

public class ServiceUnavailableException extends AppException {

    public ServiceUnavailableException(String module, String reason) {
        super("SERVICE_UNAVAILABLE", module, reason);
    }
}
