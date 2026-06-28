package com.examagent.common.response;

import java.time.OffsetDateTime;
import java.util.Map;

public record ApiError(
        String code,
        String module,
        String reason,
        String path,
        OffsetDateTime timestamp,
        Map<String, Object> details
) {
}
