package com.examagent.user.controller;

import com.examagent.common.response.ApiResponse;
import com.examagent.common.security.AuthenticatedUser;
import com.examagent.user.service.AuthService;
import com.examagent.user.service.UserStudyService;
import com.examagent.user.vo.StudyProfileResponse;
import com.examagent.user.vo.UserProfileResponse;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final AuthService authService;
    private final UserStudyService userStudyService;

    public UserController(AuthService authService, UserStudyService userStudyService) {
        this.authService = authService;
        this.userStudyService = userStudyService;
    }

    @GetMapping("/me")
    public ApiResponse<UserProfileResponse> getCurrentUser(@AuthenticationPrincipal AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(authService.getProfile(authenticatedUser.id()));
    }

    @GetMapping("/me/study-profiles")
    public ApiResponse<List<StudyProfileResponse>> getStudyProfiles(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(userStudyService.listStudyProfiles(authenticatedUser.id()));
    }
}
