package com.holmes.aiservice.rag;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class VectorStoreService {

    private final JdbcTemplate jdbcTemplate;
    private final EmbeddingModel embeddingModel;
    private final int embeddingDimension;

    public VectorStoreService(JdbcTemplate jdbcTemplate,
                              EmbeddingModel embeddingModel,
                              @Value("${rag.embedding-dimension}") int embeddingDimension) {
        this.jdbcTemplate = jdbcTemplate;
        this.embeddingModel = embeddingModel;
        this.embeddingDimension = embeddingDimension;
    }

    public int countDocuments() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM rag_documents", Integer.class);
        return count == null ? 0 : count;
    }

    public void upsert(String docId, String content, String metadataJson) {
        float[] vector = embed(content);
        String sql = "INSERT INTO rag_documents (id, content, metadata, embedding) "
                + "VALUES (?, ?, ?::jsonb, ?::vector) "
                + "ON CONFLICT (id) DO UPDATE SET content=EXCLUDED.content, metadata=EXCLUDED.metadata, embedding=EXCLUDED.embedding";
        jdbcTemplate.update(sql, docId, content, metadataJson, toVectorLiteral(vector));
    }

    public List<RagChunk> search(String query, int limit) {
        float[] vector = embed(query);
        String sql = "SELECT id, content, metadata FROM rag_documents ORDER BY embedding <-> ?::vector LIMIT ?";
        return jdbcTemplate.query(sql,
                (rs, rowNum) -> new RagChunk(
                        rs.getString("id"),
                        rs.getString("content"),
                        rs.getString("metadata")
                ),
                toVectorLiteral(vector),
                limit
        );
    }

    private float[] embed(String text) {
        Response<Embedding> response = embeddingModel.embed(text);
        Embedding embedding = response.content();
        float[] vector = embedding.vector();
        if (vector.length != embeddingDimension) {
            throw new IllegalStateException("Embedding dimension mismatch: expected " + embeddingDimension + " but got " + vector.length);
        }
        return vector;
    }

    private String toVectorLiteral(float[] vector) {
        StringBuilder builder = new StringBuilder();
        builder.append('[');
        for (int i = 0; i < vector.length; i++) {
            if (i > 0) builder.append(',');
            builder.append(vector[i]);
        }
        builder.append(']');
        return builder.toString();
    }

    public record RagChunk(String id, String content, String metadata) {
    }
}
