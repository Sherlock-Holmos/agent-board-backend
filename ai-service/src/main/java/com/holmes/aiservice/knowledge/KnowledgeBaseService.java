package com.holmes.aiservice.knowledge;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class KnowledgeBaseService {

    private static final String KB_PATH = "knowledge/agent_knowledge.md";
    private static final Pattern TOKEN_PATTERN = Pattern.compile("\\p{L}+|\\d+");

    private volatile List<String> chunks;

    public List<String> retrieve(String query, int limit) {
        List<String> source = loadChunks();
        if (source.isEmpty() || query == null || query.trim().isEmpty()) {
            return List.of();
        }
        List<String> tokens = tokenize(query);
        if (tokens.isEmpty()) {
            return List.of();
        }
        List<ScoredChunk> scored = new ArrayList<>();
        for (String chunk : source) {
            int score = score(chunk, tokens);
            if (score > 0) {
                scored.add(new ScoredChunk(chunk, score));
            }
        }
        scored.sort(Comparator.comparingInt(ScoredChunk::score).reversed());
        List<String> result = new ArrayList<>();
        for (int i = 0; i < scored.size() && i < limit; i++) {
            result.add(scored.get(i).chunk());
        }
        return result;
    }

    public List<String> loadAllChunks() {
        return new ArrayList<>(loadChunks());
    }

    private List<String> loadChunks() {
        if (chunks != null) {
            return chunks;
        }
        synchronized (this) {
            if (chunks != null) {
                return chunks;
            }
            chunks = splitChunks(readKnowledgeFile());
            return chunks;
        }
    }

    private String readKnowledgeFile() {
        try {
            ClassPathResource resource = new ClassPathResource(KB_PATH);
            try (InputStream input = resource.getInputStream();
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    output.write(buffer, 0, read);
                }
                return new String(output.toByteArray(), StandardCharsets.UTF_8);
            }
        } catch (IOException ex) {
            return "";
        }
    }

    private List<String> splitChunks(String content) {
        if (content == null || content.trim().isEmpty()) {
            return List.of();
        }
        String[] blocks = content.split("\\n\\s*\\n");
        List<String> result = new ArrayList<>();
        for (String block : blocks) {
            String trimmed = block.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }

    private List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        Matcher matcher = TOKEN_PATTERN.matcher(text.toLowerCase());
        while (matcher.find()) {
            tokens.add(matcher.group());
        }
        return tokens;
    }

    private int score(String chunk, List<String> tokens) {
        String lower = chunk.toLowerCase();
        int score = 0;
        for (String token : tokens) {
            if (lower.contains(token)) {
                score += 1;
            }
        }
        return score;
    }

    private record ScoredChunk(String chunk, int score) {
    }
}
