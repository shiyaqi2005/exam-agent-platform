package com.examagent.agent.controller;

import com.examagent.agent.dto.ChatRequest;
import com.examagent.agent.dto.CreateChatSessionRequest;
import com.examagent.agent.service.AgentChatService;
import com.examagent.agent.service.ChatSessionService;
import com.examagent.agent.vo.ChatAnswerResponse;
import com.examagent.agent.vo.ChatSessionDetailResponse;
import com.examagent.agent.vo.ChatSessionSummaryResponse;
import com.examagent.common.response.ApiResponse;
import com.examagent.common.security.AuthenticatedUser;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/agent/chat")
public class AgentChatController {

    private final ChatSessionService chatSessionService;
    private final AgentChatService agentChatService;

    public AgentChatController(ChatSessionService chatSessionService,
                               AgentChatService agentChatService) {
        this.chatSessionService = chatSessionService;
        this.agentChatService = agentChatService;
    }

    @PostMapping("/sessions")
    public ApiResponse<ChatSessionSummaryResponse> createSession(@AuthenticationPrincipal AuthenticatedUser user,
                                                                 @Valid @RequestBody CreateChatSessionRequest request) {
        return ApiResponse.success(chatSessionService.create(user.id(), request));
    }

    @GetMapping("/sessions")
    public ApiResponse<List<ChatSessionSummaryResponse>> listSessions(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.success(chatSessionService.list(user.id()));
    }

    @GetMapping("/sessions/{sessionId}")
    public ApiResponse<ChatSessionDetailResponse> getSession(@AuthenticationPrincipal AuthenticatedUser user,
                                                             @PathVariable Long sessionId) {
        return ApiResponse.success(chatSessionService.get(user.id(), sessionId));
    }

    @PostMapping
    public ApiResponse<ChatAnswerResponse> chat(@AuthenticationPrincipal AuthenticatedUser user,
                                                @Valid @RequestBody ChatRequest request) {
        return ApiResponse.success(agentChatService.chat(user.id(), request));
    }

    @PostMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@AuthenticationPrincipal AuthenticatedUser user,
                             @Valid @RequestBody ChatRequest request) {
        return agentChatService.stream(user.id(), request);
    }
}
