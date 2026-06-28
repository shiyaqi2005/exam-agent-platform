package com.examagent.graph.controller;

import com.examagent.common.response.ApiResponse;
import com.examagent.common.security.AuthenticatedUser;
import com.examagent.graph.dto.GenerateKnowledgeGraphRequest;
import com.examagent.graph.service.KnowledgeGraphService;
import com.examagent.graph.vo.KnowledgeGraphVersionResponse;
import com.examagent.graph.vo.MindmapResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class KnowledgeGraphController {

    private final KnowledgeGraphService knowledgeGraphService;

    public KnowledgeGraphController(KnowledgeGraphService knowledgeGraphService) {
        this.knowledgeGraphService = knowledgeGraphService;
    }

    @PostMapping("/courses/{courseId}/knowledge-graph/generate")
    public ApiResponse<KnowledgeGraphVersionResponse> generate(@AuthenticationPrincipal AuthenticatedUser user,
                                                               @PathVariable Long courseId,
                                                               @Valid @RequestBody GenerateKnowledgeGraphRequest request) {
        return ApiResponse.success(knowledgeGraphService.generate(user.id(), courseId, request));
    }

    @GetMapping("/courses/{courseId}/knowledge-graph")
    public ApiResponse<KnowledgeGraphVersionResponse> getGraph(@AuthenticationPrincipal AuthenticatedUser user,
                                                               @PathVariable Long courseId,
                                                               @RequestParam(required = false) Long chapterId) {
        return ApiResponse.success(knowledgeGraphService.getLatestGraph(user.id(), courseId, chapterId));
    }

    @GetMapping("/courses/{courseId}/mindmap")
    public ApiResponse<MindmapResponse> getMindmap(@AuthenticationPrincipal AuthenticatedUser user,
                                                   @PathVariable Long courseId,
                                                   @RequestParam(required = false) Long chapterId) {
        return ApiResponse.success(knowledgeGraphService.getLatestMindmap(user.id(), courseId, chapterId));
    }
}
