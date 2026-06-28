package com.examagent.user.vo;

import java.time.OffsetDateTime;
import java.util.List;

public record UserProfileResponse(
        Long id,
        String username,
        String email,
        String displayName,
        String status,
        List<String> roles,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
