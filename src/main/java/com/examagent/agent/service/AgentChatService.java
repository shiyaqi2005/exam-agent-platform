package com.examagent.agent.service;

import com.examagent.agent.dto.ChatRequest;
import com.examagent.agent.entity.AgentExecutionLog;
import com.examagent.agent.entity.AgentExecutionStatus;
import com.examagent.agent.entity.ChatMessage;
import com.examagent.agent.entity.ChatMessageRole;
import com.examagent.agent.entity.ChatMessageSource;
import com.examagent.agent.entity.ChatSession;
import com.examagent.agent.prompts.PromptTemplateService;
import com.examagent.agent.repository.AgentExecutionLogRepository;
import com.examagent.agent.repository.ChatMessageRepository;
import com.examagent.agent.repository.ChatMessageSourceRepository;
import com.examagent.agent.vo.ChatAnswerResponse;
import com.examagent.agent.vo.ChatMessageResponse;
import com.examagent.agent.vo.ChatSourceResponse;
import com.examagent.common.exception.AppException;
import com.examagent.knowledgebase.repository.DocumentChunkRepository;
import com.examagent.retrieval.dto.RetrievalSearchRequest;
import com.examagent.retrieval.service.RetrievalQueryService;
import com.examagent.retrieval.vo.RetrievalChunkResponse;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

@Service
public class AgentChatService {

    private final ChatSessionService chatSessionService;
    private final AgentExecutionLogRepository agentExecutionLogRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ChatMessageSourceRepository chatMessageSourceRepository;
    private final RetrievalQueryService retrievalQueryService;
    private final PromptTemplateService promptTemplateService;
    private final ChatClient chatClient;
    private final DocumentChunkRepository documentChunkRepository;
    private final TransactionTemplate transactionTemplate;

    public AgentChatService(ChatSessionService chatSessionService,
                            AgentExecutionLogRepository agentExecutionLogRepository,
                            ChatMessageRepository chatMessageRepository,
                            ChatMessageSourceRepository chatMessageSourceRepository,
                            RetrievalQueryService retrievalQueryService,
                            PromptTemplateService promptTemplateService,
                            ChatClient.Builder chatClientBuilder,
                            DocumentChunkRepository documentChunkRepository,
                            TransactionTemplate transactionTemplate) {
        this.chatSessionService = chatSessionService;
        this.agentExecutionLogRepository = agentExecutionLogRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.chatMessageSourceRepository = chatMessageSourceRepository;
        this.retrievalQueryService = retrievalQueryService;
        this.promptTemplateService = promptTemplateService;
        this.chatClient = chatClientBuilder.build();
        this.documentChunkRepository = documentChunkRepository;
        this.transactionTemplate = transactionTemplate;
    }

    public ChatAnswerResponse chat(Long userId, ChatRequest request) {
        PreparedChat prepared = prepareChat(userId, request);
        try {
            String assistantContent = chatClient.prompt()
                    .system(prepared.systemPrompt())
                    .user(prepared.userPrompt())
                    .call()
                    .content();
            if (assistantContent == null || assistantContent.isBlank()) {
                throw new AppException("INVALID_MODEL_RESPONSE", "agent", "Chat model returned empty content");
            }
            return persistAssistantAnswer(prepared, assistantContent);
        } catch (RuntimeException exception) {
            markExecutionFailed(prepared.executionLogId(), exception.getMessage());
            throw exception;
        }
    }

    public SseEmitter stream(Long userId, ChatRequest request) {
        SseEmitter emitter = new SseEmitter(0L);
        PreparedChat prepared;
        try {
            prepared = prepareChat(userId, request);
        } catch (RuntimeException exception) {
            emitter.completeWithError(exception);
            return emitter;
        }

        StringBuilder contentBuilder = new StringBuilder();
        Flux<String> stream = chatClient.prompt()
                .system(prepared.systemPrompt())
                .user(prepared.userPrompt())
                .stream()
                .content();

        stream.subscribe(
                delta -> {
                    if (delta == null || delta.isEmpty()) {
                        return;
                    }
                    contentBuilder.append(delta);
                    sendEvent(emitter, "delta", delta);
                },
                throwable -> {
                    markExecutionFailed(prepared.executionLogId(), throwable.getMessage());
                    emitter.completeWithError(throwable);
                },
                () -> {
                    try {
                        ChatAnswerResponse response = persistAssistantAnswer(prepared, contentBuilder.toString());
                        sendEvent(emitter, "message", response.assistantMessage());
                        sendEvent(emitter, "sources", response.sources());
                        sendEvent(emitter, "done", "completed");
                        emitter.complete();
                    } catch (RuntimeException exception) {
                        markExecutionFailed(prepared.executionLogId(), exception.getMessage());
                        emitter.completeWithError(exception);
                    }
                }
        );
        return emitter;
    }

    private PreparedChat prepareChat(Long userId, ChatRequest request) {
        PreparedChat base = transactionTemplate.execute(status -> {
            String question = request.message().trim();
            ChatSession session = chatSessionService.requireOwnedSession(userId, request.sessionId());
            session.setUpdatedAt(OffsetDateTime.now());

            ChatMessage userMessage = new ChatMessage();
            userMessage.setSession(session);
            userMessage.setRole(ChatMessageRole.USER);
            userMessage.setContent(question);
            userMessage = chatMessageRepository.save(userMessage);

            List<String> historyLines = chatMessageRepository.findTop12BySessionIdOrderByCreatedAtDesc(session.getId())
                    .stream()
                    .sorted(Comparator.comparing(ChatMessage::getCreatedAt))
                    .map(message -> message.getRole().name() + ": " + message.getContent())
                    .toList();

            AgentExecutionLog executionLog = new AgentExecutionLog();
            executionLog.setSession(session);
            executionLog.setUserMessage(userMessage);
            executionLog.setStatus(AgentExecutionStatus.RUNNING);
            executionLog.setQuestion(question);
            executionLog.setRetrievedChunkCount(0);
            executionLog.setStartedAt(OffsetDateTime.now());
            executionLog = agentExecutionLogRepository.save(executionLog);

            return new PreparedChat(
                    userId,
                    session.getId(),
                    session.getCourse().getId(),
                    userMessage.getId(),
                    executionLog.getId(),
                    question,
                    historyLines,
                    List.of(),
                    promptTemplateService.buildSystemPrompt(),
                    ""
            );
        });
        try {
            List<RetrievalChunkResponse> contexts = retrievalQueryService.ragContext(
                    userId,
                    new RetrievalSearchRequest(base.question(), base.courseId(), null, request.topK(), null)
            );
            return transactionTemplate.execute(status -> {
                AgentExecutionLog executionLog = agentExecutionLogRepository.findById(base.executionLogId())
                        .orElseThrow(() -> new AppException("NOT_FOUND", "agent",
                                "Agent execution log not found: " + base.executionLogId()));
                executionLog.setRetrievedChunkCount(contexts.size());
                return new PreparedChat(
                        base.userId(),
                        base.sessionId(),
                        base.courseId(),
                        base.userMessageId(),
                        base.executionLogId(),
                        base.question(),
                        base.historyLines(),
                        contexts,
                        base.systemPrompt(),
                        promptTemplateService.buildUserPrompt(base.question(), base.historyLines(), contexts)
                );
            });
        } catch (RuntimeException exception) {
            markExecutionFailed(base.executionLogId(), exception.getMessage());
            throw exception;
        }
    }

    private ChatAnswerResponse persistAssistantAnswer(PreparedChat prepared, String assistantContent) {
        if (assistantContent == null || assistantContent.isBlank()) {
            throw new AppException("INVALID_MODEL_RESPONSE", "agent", "Chat model returned empty content");
        }
        return transactionTemplate.execute(status -> {
            ChatSession session = chatSessionService.requireOwnedSession(prepared.userId(), prepared.sessionId());
            session.setUpdatedAt(OffsetDateTime.now());

            ChatMessage userMessage = chatMessageRepository.findById(prepared.userMessageId())
                    .orElseThrow(() -> new AppException("NOT_FOUND", "agent",
                            "User chat message not found: " + prepared.userMessageId()));

            ChatMessage assistantMessage = new ChatMessage();
            assistantMessage.setSession(session);
            assistantMessage.setRole(ChatMessageRole.ASSISTANT);
            assistantMessage.setContent(assistantContent);
            assistantMessage = chatMessageRepository.save(assistantMessage);

            List<ChatSourceResponse> sources = saveSources(assistantMessage, prepared.contexts());
            AgentExecutionLog executionLog = agentExecutionLogRepository.findById(prepared.executionLogId())
                    .orElseThrow(() -> new AppException("NOT_FOUND", "agent",
                            "Agent execution log not found: " + prepared.executionLogId()));
            executionLog.setAssistantMessage(assistantMessage);
            executionLog.setStatus(AgentExecutionStatus.SUCCEEDED);
            executionLog.setFinishedAt(OffsetDateTime.now());
            executionLog.setErrorMessage(null);

            return new ChatAnswerResponse(
                    session.getId(),
                    new ChatMessageResponse(
                            userMessage.getId(),
                            userMessage.getRole().name(),
                            userMessage.getContent(),
                            userMessage.getCreatedAt(),
                            List.of()
                    ),
                    new ChatMessageResponse(
                            assistantMessage.getId(),
                            assistantMessage.getRole().name(),
                            assistantMessage.getContent(),
                            assistantMessage.getCreatedAt(),
                            sources
                    ),
                    sources
            );
        });
    }

    private void markExecutionFailed(Long executionLogId, String errorMessage) {
        transactionTemplate.executeWithoutResult(status -> {
            AgentExecutionLog executionLog = agentExecutionLogRepository.findById(executionLogId)
                    .orElseThrow(() -> new AppException("NOT_FOUND", "agent",
                            "Agent execution log not found: " + executionLogId));
            executionLog.setStatus(AgentExecutionStatus.FAILED);
            executionLog.setFinishedAt(OffsetDateTime.now());
            executionLog.setErrorMessage(errorMessage);
        });
    }

    private List<ChatSourceResponse> saveSources(ChatMessage assistantMessage, List<RetrievalChunkResponse> contexts) {
        Map<String, com.examagent.knowledgebase.entity.DocumentChunk> chunkMap = documentChunkRepository.findByChunkIdIn(
                contexts.stream().map(RetrievalChunkResponse::chunkId).toList()
        ).stream().collect(java.util.stream.Collectors.toMap(
                com.examagent.knowledgebase.entity.DocumentChunk::getChunkId,
                Function.identity()
        ));

        int rank = 1;
        ArrayList<ChatSourceResponse> sources = new ArrayList<>();
        for (RetrievalChunkResponse context : contexts) {
            var chunk = chunkMap.get(context.chunkId());
            if (chunk == null) {
                continue;
            }
            ChatMessageSource source = new ChatMessageSource();
            source.setMessage(assistantMessage);
            source.setChunk(chunk);
            source.setRankNo(rank++);
            source.setScore(context.score() != null ? context.score() : 0.0);
            chatMessageSourceRepository.save(source);
            sources.add(new ChatSourceResponse(
                    chunk.getChunkId(),
                    source.getScore(),
                    chunk.getFile().getId(),
                    chunk.getFile().getOriginalFileName(),
                    chunk.getCourse().getId(),
                    chunk.getContentType().name(),
                    chunk.getTitle(),
                    chunk.getChapterTitle(),
                    chunk.getPageNo(),
                    chunk.getSlideNo(),
                    chunk.getContent()
            ));
        }
        return sources;
    }

    private void sendEvent(SseEmitter emitter, String eventName, Object data) {
        try {
            emitter.send(SseEmitter.event().name(eventName).data(data));
        } catch (IOException exception) {
            throw new AppException("SSE_STREAM_ERROR", "agent", "Failed to send SSE event: " + exception.getMessage());
        }
    }

    private record PreparedChat(
            Long userId,
            Long sessionId,
            Long courseId,
            Long userMessageId,
            Long executionLogId,
            String question,
            List<String> historyLines,
            List<RetrievalChunkResponse> contexts,
            String systemPrompt,
            String userPrompt
    ) {
    }
}
