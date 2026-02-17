package com.holmes.aiservice.rag;

import com.holmes.aiservice.knowledge.KnowledgeBaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.List;

@Component
public class KnowledgeIndexer {

    private static final Logger logger = LoggerFactory.getLogger(KnowledgeIndexer.class);

    private final VectorStoreService vectorStoreService;
    private final KnowledgeBaseService knowledgeBaseService;

    public KnowledgeIndexer(VectorStoreService vectorStoreService,
                            KnowledgeBaseService knowledgeBaseService) {
        this.vectorStoreService = vectorStoreService;
        this.knowledgeBaseService = knowledgeBaseService;
    }

    @PostConstruct
    public void init() {
        try {
            if (vectorStoreService.countDocuments() > 0) {
                logger.info("RAG index already exists, skipping bootstrap.");
                return;
            }
            List<String> chunks = knowledgeBaseService.loadAllChunks();
            int index = 1;
            for (String chunk : chunks) {
                String id = "kb-" + index++;
                vectorStoreService.upsert(id, chunk, "{\"source\":\"knowledge\"}");
            }
            logger.info("RAG index bootstrap completed: {} chunks.", chunks.size());
        } catch (Exception ex) {
            logger.warn("RAG index bootstrap failed.", ex);
        }
    }
}
