package com.holmes.aiservice.rag;

import com.holmes.aiservice.knowledge.KnowledgeBaseService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RagService {

    private final VectorStoreService vectorStoreService;
    private final KnowledgeBaseService knowledgeBaseService;
    private final int topK;

    public RagService(VectorStoreService vectorStoreService,
                      KnowledgeBaseService knowledgeBaseService,
                      @Value("${rag.top-k}") int topK) {
        this.vectorStoreService = vectorStoreService;
        this.knowledgeBaseService = knowledgeBaseService;
        this.topK = topK;
    }

    public String buildContext(String query) {
        List<VectorStoreService.RagChunk> chunks = vectorStoreService.search(query, topK);
        if (chunks.isEmpty()) {
            return fallbackContext(query);
        }
        StringBuilder builder = new StringBuilder();
        builder.append("参考资料(仅用于工具调用与字段约束，禁止生成SQL):\n");
        for (VectorStoreService.RagChunk chunk : chunks) {
            builder.append(chunk.content()).append("\n---\n");
        }
        return builder.toString();
    }

    private String fallbackContext(String query) {
        List<String> snippets = knowledgeBaseService.retrieve(query, topK);
        if (snippets.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        builder.append("参考资料(仅用于工具调用与字段约束，禁止生成SQL):\n");
        for (String snippet : snippets) {
            builder.append(snippet).append("\n---\n");
        }
        return builder.toString();
    }
}
