package com.examagent.agent.vo;

import java.util.List;

public record ChatAnswerResponse(
        Long sessionId,
        ChatMessageResponse userMessage,
        ChatMessageResponse assistantMessage,
        List<ChatSourceResponse> sources
) {
}
