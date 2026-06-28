package com.examagent.retrieval.service;

import com.examagent.retrieval.vo.RetrievalChunkResponse;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class RetrievalRerankService {

    public List<RetrievalChunkResponse> rerank(String query, List<RetrievalChunkResponse> chunks) {
        Set<String> queryTerms = tokenize(query);
        return chunks.stream()
                .sorted(Comparator.comparingDouble((RetrievalChunkResponse chunk) -> score(queryTerms, chunk)).reversed())
                .toList();
    }

    private double score(Set<String> queryTerms, RetrievalChunkResponse chunk) {
        double vectorScore = chunk.score() != null ? chunk.score() : 0.0;
        Set<String> chunkTerms = tokenize("%s %s %s %s %s".formatted(
                safe(chunk.title()),
                safe(chunk.chapterTitle()),
                safe(chunk.content()),
                safe(chunk.ocrText()),
                safe(chunk.caption())
        ));
        long overlap = queryTerms.stream().filter(chunkTerms::contains).count();
        double lexicalScore = queryTerms.isEmpty() ? 0.0 : (double) overlap / queryTerms.size();
        return vectorScore * 0.8 + lexicalScore * 0.2;
    }

    private Set<String> tokenize(String text) {
        return Arrays.stream(text.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+"))
                .filter(token -> !token.isBlank())
                .collect(Collectors.toSet());
    }

    private String safe(String value) {
        return value != null ? value : "";
    }
}
