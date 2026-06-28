package com.examagent.graph.prompts;

import com.examagent.course.entity.Chapter;
import com.examagent.course.entity.Course;
import com.examagent.course.entity.KnowledgePoint;
import com.examagent.course.entity.KnowledgePointEdge;
import com.examagent.retrieval.vo.RetrievalChunkResponse;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class KnowledgeGraphPromptService {

    public String buildSystemPrompt() {
        return """
                你是期末考试智能复习平台中的知识图谱整理助手。
                你必须基于课程结构和检索证据生成知识图谱与 Mermaid mindmap。
                不允许编造不存在的章节、知识点或依赖关系。
                输出必须严格包含 [GRAPH_JSON] 和 [MERMAID] 两个部分。
                """;
    }

    public String buildUserPrompt(Course course,
                                  Chapter chapter,
                                  List<KnowledgePoint> knowledgePoints,
                                  List<KnowledgePointEdge> edges,
                                  String retrievalQuery,
                                  List<RetrievalChunkResponse> chunks) {
        String scope = chapter == null ? "课程总览" : "章节: " + chapter.getTitle();
        String knowledgePointText = knowledgePoints.isEmpty()
                ? "无已录入知识点"
                : knowledgePoints.stream()
                .map(point -> "- %s | chapter=%s | importance=%s".formatted(
                        point.getName(),
                        point.getChapter() != null ? point.getChapter().getTitle() : "未绑定章节",
                        point.getImportance()
                ))
                .reduce((a, b) -> a + "\n" + b)
                .orElse("无已录入知识点");
        String edgeText = edges.isEmpty()
                ? "无已录入关系"
                : edges.stream()
                .map(edge -> "- %s -> %s (%s)".formatted(
                        edge.getSourceKnowledgePoint().getName(),
                        edge.getTargetKnowledgePoint().getName(),
                        edge.getRelationType().name()
                ))
                .reduce((a, b) -> a + "\n" + b)
                .orElse("无已录入关系");
        String evidence = chunks.isEmpty()
                ? "无可用证据"
                : chunks.stream().map(this::formatChunk).reduce((a, b) -> a + "\n\n" + b).orElse("无可用证据");

        return """
                [课程]
                %s

                [范围]
                %s

                [检索查询]
                %s

                [已录入知识点]
                %s

                [已录入关系]
                %s

                [检索证据]
                %s

                请输出以下格式，且不要输出其他内容：

                [GRAPH_JSON]
                {
                  "scope": "...",
                  "nodes": [{"id":"...","label":"...","type":"chapter|knowledge_point","chapter":"...","importance":3}],
                  "edges": [{"source":"...","target":"...","relation":"DEPENDS_ON|RELATED_TO|CONFUSED_WITH","reason":"..."}]
                }

                [MERMAID]
                mindmap
                  root((%s))
                    ...
                """.formatted(course.getTitle(), scope, retrievalQuery, knowledgePointText, edgeText, evidence, course.getTitle());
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
