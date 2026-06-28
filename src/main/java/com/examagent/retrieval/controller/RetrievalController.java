package com.examagent.retrieval.controller;

import com.examagent.common.response.ApiResponse;
import com.examagent.common.security.AuthenticatedUser;
import com.examagent.retrieval.dto.RetrievalSearchRequest;
import com.examagent.retrieval.service.RetrievalQueryService;
import com.examagent.retrieval.vo.RetrievalChunkResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/retrieval")
public class RetrievalController {

    private final RetrievalQueryService retrievalQueryService;

    public RetrievalController(RetrievalQueryService retrievalQueryService) {
        this.retrievalQueryService = retrievalQueryService;
    }

    @PostMapping("/search")
    public ApiResponse<List<RetrievalChunkResponse>> search(@AuthenticationPrincipal AuthenticatedUser user,
                                                            @Valid @RequestBody RetrievalSearchRequest request) {
        return ApiResponse.success(retrievalQueryService.search(user.id(), request));
    }

    @PostMapping("/search-image")
    public ApiResponse<List<RetrievalChunkResponse>> searchImage(@AuthenticationPrincipal AuthenticatedUser user,
                                                                 @Valid @RequestBody RetrievalSearchRequest request) {
        return ApiResponse.success(retrievalQueryService.search(user.id(), request));
    }

    @PostMapping("/rag-context")
    public ApiResponse<List<RetrievalChunkResponse>> ragContext(@AuthenticationPrincipal AuthenticatedUser user,
                                                                @Valid @RequestBody RetrievalSearchRequest request) {
        return ApiResponse.success(retrievalQueryService.ragContext(user.id(), request));
    }
}
