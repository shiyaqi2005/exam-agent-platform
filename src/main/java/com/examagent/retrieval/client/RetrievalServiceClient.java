package com.examagent.retrieval.client;

import com.examagent.common.exception.ServiceUnavailableException;
import com.examagent.retrieval.config.RetrievalServiceProperties;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class RetrievalServiceClient {

    private final RestClient restClient;

    public RetrievalServiceClient(RetrievalServiceProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.timeoutMillis());
        requestFactory.setReadTimeout(properties.timeoutMillis());
        this.restClient = RestClient.builder()
                .baseUrl(properties.baseUrl())
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .requestFactory(requestFactory)
                .build();
    }

    public void replaceFileChunks(ReplaceFileChunksRequest request) {
        try {
            restClient.post()
                    .uri("/files/replace")
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            throw new ServiceUnavailableException("retrieval", "Failed to sync chunks to retrieval service: " + exception.getMessage());
        }
    }

    public SearchResponse search(SearchRequest request) {
        try {
            SearchResponse response = restClient.post()
                    .uri("/search")
                    .body(request)
                    .retrieve()
                    .body(SearchResponse.class);
            return response != null ? response : new SearchResponse(List.of());
        } catch (RestClientException exception) {
            throw new ServiceUnavailableException("retrieval", "Failed to query retrieval service: " + exception.getMessage());
        }
    }

    public record ReplaceFileChunksRequest(Long fileId, List<ChunkPayload> chunks) {
    }

    public record ChunkPayload(
            String chunkId,
            Long userId,
            Long courseId,
            Long fileId,
            Long chapterId,
            String contentType,
            String title,
            String chapterTitle,
            Integer pageNo,
            Integer slideNo,
            String content,
            String ocrText,
            String caption
    ) {
    }

    public record SearchRequest(
            String query,
            Integer topK,
            Long userId,
            Long courseId,
            Long fileId,
            List<String> contentTypes
    ) {
    }

    public record SearchResponse(List<SearchHit> hits) {
    }

    public record SearchHit(String chunkId, Double score) {
    }
}
