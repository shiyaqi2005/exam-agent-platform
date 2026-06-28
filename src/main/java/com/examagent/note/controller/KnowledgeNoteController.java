package com.examagent.note.controller;

import com.examagent.common.response.ApiResponse;
import com.examagent.common.security.AuthenticatedUser;
import com.examagent.note.dto.GenerateKnowledgeNoteRequest;
import com.examagent.note.dto.RegenerateKnowledgeNoteRequest;
import com.examagent.note.service.KnowledgeNoteService;
import com.examagent.note.vo.KnowledgeNoteDetailResponse;
import com.examagent.note.vo.KnowledgeNoteSummaryResponse;
import com.examagent.note.vo.KnowledgeNoteVersionResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class KnowledgeNoteController {

    private final KnowledgeNoteService knowledgeNoteService;

    public KnowledgeNoteController(KnowledgeNoteService knowledgeNoteService) {
        this.knowledgeNoteService = knowledgeNoteService;
    }

    @PostMapping("/courses/{courseId}/notes/generate")
    public ApiResponse<KnowledgeNoteDetailResponse> generate(@AuthenticationPrincipal AuthenticatedUser user,
                                                             @PathVariable Long courseId,
                                                             @Valid @RequestBody GenerateKnowledgeNoteRequest request) {
        return ApiResponse.success(knowledgeNoteService.generate(user.id(), courseId, request));
    }

    @GetMapping("/courses/{courseId}/notes")
    public ApiResponse<List<KnowledgeNoteSummaryResponse>> list(@AuthenticationPrincipal AuthenticatedUser user,
                                                                @PathVariable Long courseId) {
        return ApiResponse.success(knowledgeNoteService.list(user.id(), courseId));
    }

    @GetMapping("/notes/{noteId}")
    public ApiResponse<KnowledgeNoteDetailResponse> get(@AuthenticationPrincipal AuthenticatedUser user,
                                                        @PathVariable Long noteId) {
        return ApiResponse.success(knowledgeNoteService.get(user.id(), noteId));
    }

    @PostMapping("/notes/{noteId}/regenerate")
    public ApiResponse<KnowledgeNoteDetailResponse> regenerate(@AuthenticationPrincipal AuthenticatedUser user,
                                                               @PathVariable Long noteId,
                                                               @Valid @RequestBody RegenerateKnowledgeNoteRequest request) {
        return ApiResponse.success(knowledgeNoteService.regenerate(user.id(), noteId, request));
    }

    @GetMapping("/notes/{noteId}/versions")
    public ApiResponse<List<KnowledgeNoteVersionResponse>> listVersions(@AuthenticationPrincipal AuthenticatedUser user,
                                                                        @PathVariable Long noteId) {
        return ApiResponse.success(knowledgeNoteService.listVersions(user.id(), noteId));
    }
}
