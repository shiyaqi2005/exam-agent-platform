package com.examagent.agent.prompts;

import com.examagent.retrieval.vo.RetrievalChunkResponse;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PromptTemplateService {

    public String buildSystemPrompt() {
        return """
                你是期末考试智能复习助手。
                你的回答必须优先基于提供的课程资料证据。
                如果证据不足，必须明确说明资料不足，不能编造。
                回答要面向考试复习，尽量给出简洁结论、关键点和必要的区分说明。
                当引用资料时，优先结合文件名、章节、页码或 slide 信息。
                """;
    }

    public String buildUserPrompt(String question,
                                  List<String> historyLines,
                                  List<RetrievalChunkResponse> chunks) {
        String history = historyLines.isEmpty() ? "无历史消息" : String.join(System.lineSeparator(), historyLines);
        String evidence = chunks.isEmpty()
                ? "无可用证据"
                : chunks.stream()
                .map(this::formatChunk)
                .reduce((a, b) -> a + System.lineSeparator() + System.lineSeparator() + b)
                .orElse("无可用证据");

        return """
                [会话历史]
                %s

                [用户问题]
                %s

                [检索证据]
                %s

                请基于检索证据回答。如果证据不足，请明确说明不足点。
                """.formatted(history, question, evidence);
    }

    private String formatChunk(RetrievalChunkResponse chunk) {
        return """
                chunk_id: %s
                file: %s
                chapter: %s
                page: %s
                slide: %s
                content:
                %s
                """.formatted(
                chunk.chunkId(),
                chunk.fileName(),
                chunk.chapterTitle(),
                chunk.pageNo(),
                chunk.slideNo(),
                chunk.content()
        );
    }
}
