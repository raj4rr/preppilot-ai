package com.preppilot.ai;

import com.preppilot.common.ExamType;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class RagService {
    private final VectorStore vectorStore;

    public RagService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void ingest(ExamType examType, String title, String content, String source, String sourceDate) {
        Map<String, Object> metadata = Map.of(
                "examType", examType.name(),
                "title", title,
                "source", source == null ? "User-provided study material" : source,
                "sourceDate", sourceDate == null ? "Not supplied" : sourceDate
        );
        Document document = new Document(UUID.randomUUID().toString(), content, metadata);
        vectorStore.add(List.of(document));
    }

    public List<Document> search(String query, ExamType examType, int topK) {
        try {
            return vectorStore.similaritySearch(SearchRequest.builder()
                            .query(query)
                            .topK(Math.max(topK * 5, 20))
                            .build())
                    .stream()
                    .filter(document -> examType.name().equalsIgnoreCase(
                            String.valueOf(document.getMetadata().get("examType"))))
                    .limit(topK)
                    .toList();
        } catch (Exception ignored) {
            // Keep core tutoring available if the local embedding model is not installed yet.
            return List.of();
        }
    }

    public int countInContext(List<Document> documents) {
        return documents == null ? 0 : documents.size();
    }
}
