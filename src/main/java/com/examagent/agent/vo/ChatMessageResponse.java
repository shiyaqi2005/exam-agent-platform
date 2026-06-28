package com.examagent.agent.vo;

import java.time.OffsetDateTime;
import java.util.List;

public record ChatMessageResponse(
        Long id,
        String role,
        String content,
        OffsetDateTime createdAt,
        List<ChatSourceResponse> sources
) {
}
