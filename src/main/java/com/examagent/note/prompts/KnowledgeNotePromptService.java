package com.examagent.note.prompts;

import com.examagent.course.entity.Chapter;
import com.examagent.course.entity.Course;
import com.examagent.course.entity.KnowledgePoint;
import com.examagent.retrieval.vo.RetrievalChunkResponse;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class KnowledgeNotePromptService {

    public String buildSystemPrompt() {
        return """
                你是期末考试智能复习平台中的知识整理助手。
                你的任务是把课程资料整理为结构化 Markdown 复习笔记。
                必须优先依据提供的课程资料证据，不能编造资料中不存在的知识点。
                输出必须适合考试复习，强调高频考点、易混淆概念、公式与记忆提示。
                必须在内容中体现来源线索，例如文件名、章节、页码或 slide。
                """;
    }

    public String buildUserPrompt(Course course,
                                  Chapter chapter,
                                  KnowledgePoint knowledgePoint,
                                  String retrievalQuery,
                                  List<RetrievalChunkResponse> chunks) {
        String scope = buildScope(course, chapter, knowledgePoint);
        String evidence = chunks.isEmpty()
                ? "无可用证据"
                : chunks.stream().map(this::formatChunk).reduce((a, b) -> a + "\n\n" + b).orElse("无可用证据");

        return """
                [整理范围]
                %s

                [检索查询]
                %s

                [证据内容]
                %s

                请输出 Markdown 复习笔记，并严格包含以下结构：
                1. 一级标题
                2. 本节概览
                3. 核心知识点
                4. 高频考点
                5. 易混淆概念对比
                6. 公式 / 表格 / 图示说明
                7. 速记提示
                8. 来源说明
                """.formatted(scope, retrievalQuery, evidence);
    }

    private String buildScope(Course course, Chapter chapter, KnowledgePoint knowledgePoint) {
        StringBuilder builder = new StringBuilder()
                .append("课程: ").append(course.getTitle());
        if (chapter != null) {
            builder.append("\n章节: ").append(chapter.getTitle());
        }
        if (knowledgePoint != null) {
            builder.append("\n知识点: ").append(knowledgePoint.getName());
        }
        return builder.toString();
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
