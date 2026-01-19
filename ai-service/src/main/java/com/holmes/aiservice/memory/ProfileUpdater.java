package com.holmes.aiservice.memory;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import org.springframework.stereotype.Service;

@Service
public class ProfileUpdater {

    interface ProfileAgent {
        @SystemMessage("""
            你是用户画像维护助手。
            目标：根据对话更新用户画像，用于优化待办管理体验。
            输出要求：先输出特征词列表，中文，2-6行；
            每行包含2-4个特征词，特征词之间用顿号“、”分隔。
            最后一行必须是对用户的一句话总结，格式为“总结：...”。
            禁止输出用户ID或任何识别信息。
            如果没有新增信息，请原样返回当前画像。
            禁止输出多余解释。
            """)
        String update(String prompt);
    }

    private final ProfileAgent agent;

    public ProfileUpdater(ChatLanguageModel model) {
        this.agent = AiServices.builder(ProfileAgent.class)
                .chatLanguageModel(model)
                .build();
    }

    public String updateProfile(String currentSummary, String userMessage, String assistantMessage) {
        String summary = isBlank(currentSummary) ? "暂无" : currentSummary.trim();
        String prompt = "当前画像: " + summary + "\n"
                + "用户发言: " + nullToEmpty(userMessage) + "\n"
                + "助手回复: " + nullToEmpty(assistantMessage) + "\n"
                + "请基于对话更新画像:";
        return agent.update(prompt);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
