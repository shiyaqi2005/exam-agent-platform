package com.examagent.agent.service;

import com.examagent.agent.dto.CreateChatSessionRequest;
import com.examagent.agent.entity.ChatSession;
import com.examagent.agent.entity.ChatSessionStatus;
import com.examagent.agent.repository.ChatMessageRepository;
import com.examagent.agent.repository.ChatMessageSourceRepository;
import com.examagent.agent.repository.ChatSessionRepository;
import com.examagent.agent.vo.ChatMessageResponse;
import com.examagent.agent.vo.ChatSessionDetailResponse;
import com.examagent.agent.vo.ChatSessionSummaryResponse;
import com.examagent.agent.vo.ChatSourceResponse;
import com.examagent.common.exception.ResourceNotFoundException;
import com.examagent.course.service.CourseAuthorizationService;
import com.examagent.user.entity.UserAccount;
import com.examagent.user.repository.UserAccountRepository;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatSessionService {

    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ChatMessageSourceRepository chatMessageSourceRepository;
    private final CourseAuthorizationService courseAuthorizationService;
    private final UserAccountRepository userAccountRepository;

    public ChatSessionService(ChatSessionRepository chatSessionRepository,
                              ChatMessageRepository chatMessageRepository,
                              ChatMessageSourceRepository chatMessageSourceRepository,
                              CourseAuthorizationService courseAuthorizationService,
                              UserAccountRepository userAccountRepository) {
        this.chatSessionRepository = chatSessionRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.chatMessageSourceRepository = chatMessageSourceRepository;
        this.courseAuthorizationService = courseAuthorizationService;
        this.userAccountRepository = userAccountRepository;
    }

    @Transactional
    public ChatSessionSummaryResponse create(Long userId, CreateChatSessionRequest request) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("user", "User not found: " + userId));
        var course = courseAuthorizationService.requireMemberCourse(userId, request.courseId());
        ChatSession session = new ChatSession();
        session.setUser(user);
        session.setCourse(course);
        session.setTitle(request.title().trim());
        session.setStatus(ChatSessionStatus.ACTIVE);
        chatSessionRepository.save(session);
        return toSummary(session);
    }

    @Transactional(readOnly = true)
    public List<ChatSessionSummaryResponse> list(Long userId) {
        return chatSessionRepository.findByUserIdOrderByUpdatedAtDesc(userId)
                .stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public ChatSessionDetailResponse get(Long userId, Long sessionId) {
        ChatSession session = requireOwnedSession(userId, sessionId);
        List<ChatMessageResponse> messages = mapMessages(sessionId);
        return new ChatSessionDetailResponse(
                session.getId(),
                session.getCourse().getId(),
                session.getCourse().getTitle(),
                session.getTitle(),
                session.getStatus().name(),
                session.getCreatedAt(),
                session.getUpdatedAt(),
                messages
        );
    }

    public ChatSession requireOwnedSession(Long userId, Long sessionId) {
        return chatSessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("agent", "Chat session not found: " + sessionId));
    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponse> mapMessages(Long sessionId) {
        var messages = chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);
        Map<Long, List<ChatSourceResponse>> sources = messages.isEmpty()
                ? Collections.emptyMap()
                : messages.stream().collect(Collectors.toMap(
                        message -> message.getId(),
                        message -> chatMessageSourceRepository.findByMessageIdOrderByRankNoAsc(message.getId())
                                .stream()
                                .map(source -> new ChatSourceResponse(
                                        source.getChunk().getChunkId(),
                                        source.getScore(),
                                        source.getChunk().getFile().getId(),
                                        source.getChunk().getFile().getOriginalFileName(),
                                        source.getChunk().getCourse().getId(),
                                        source.getChunk().getContentType().name(),
                                        source.getChunk().getTitle(),
                                        source.getChunk().getChapterTitle(),
                                        source.getChunk().getPageNo(),
                                        source.getChunk().getSlideNo(),
                                        source.getChunk().getContent()
                                ))
                                .toList()
                ));

        return messages.stream()
                .map(message -> new ChatMessageResponse(
                        message.getId(),
                        message.getRole().name(),
                        message.getContent(),
                        message.getCreatedAt(),
                        sources.getOrDefault(message.getId(), List.of())
                ))
                .toList();
    }

    private ChatSessionSummaryResponse toSummary(ChatSession session) {
        return new ChatSessionSummaryResponse(
                session.getId(),
                session.getCourse().getId(),
                session.getCourse().getTitle(),
                session.getTitle(),
                session.getStatus().name(),
                session.getCreatedAt(),
                session.getUpdatedAt()
        );
    }
}
