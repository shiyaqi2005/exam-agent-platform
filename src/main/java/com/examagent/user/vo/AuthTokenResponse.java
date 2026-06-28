package com.examagent.user.vo;

public record AuthTokenResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserProfileResponse user
) {
}
