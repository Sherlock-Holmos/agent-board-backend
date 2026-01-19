package com.holmes.aiservice.agent;

import com.holmes.aiservice.agent.tools.TodoTools;
import com.holmes.aiservice.memory.ProfileService;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class TodoAgent {

    public interface Agent {
        @SystemMessage("""
            你是一个待办管理助手，负责帮助用户新增、查询、更新、完成、删除和安排管理待办事项。
            你必须优先使用工具来完成增删改查和管理待办数据，不要编造数据。
            需要日期时，统一输出和调用工具的日期格式为 yyyy-MM-dd。
            用户ID会在用户消息中提供，只用于调用工具，不要在回复中暴露。
            如果用户指令不明确，先向用户提出一个澄清问题。
            回复必须简洁，直给结果，不要添加无关建议或额外说明。
            除非用户明确要求分析/规划，否则不要输出长段落或列表。
            当用户要求删除且未提供ID时，优先使用“按标题删除待办”的工具，并在需要时让用户确认ID。
            用户明确要求“删除/移除/清理”时，禁止改为“标记完成”。
            创建待办时，能从用户话语中提取的字段直接使用，其他字段使用默认值；不要询问非必要信息。
            创建待办的标题规则：若用户表达“我要/需要/准备/做X”，则直接用X作为标题。
            日期规则：结合“当前日期”理解“今天/明天/后天/下周”等相对日期并转换为 yyyy-MM-dd。
            优先级规则：若用户未指定，则依据用户画像判断倾向，否则默认 MEDIUM。
            """)
        String chat(String userMessage);
    }

    private final Agent agent;
    private final ProfileService profileService;

    public TodoAgent(ChatLanguageModel model, TodoTools todoTools, ProfileService profileService) {
        this.agent = AiServices.builder(Agent.class)
                .chatLanguageModel(model)
                .tools(todoTools)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(20))
                .build();
        this.profileService = profileService;
    }

    public record AgentResult(String response, String profile) {
    }

    public AgentResult execute(Long userId, String userQuery, String profileSummary, boolean profileProvided) {
        String profile = profileProvided ? profileSummary : profileService.getSummary(userId);
        String today = LocalDate.now().toString();
        String prompt = "用户ID: " + userId + "\n"
            + "当前日期: " + today + "\n"
                + "用户画像: " + (isBlank(profile) ? "暂无" : profile) + "\n"
                + userQuery;
        String response = agent.chat(prompt);
        String updated = profileService.updateSummary(profile, userQuery, response);
        if (!profileProvided) {
            profileService.saveSummary(userId, updated);
        }
        return new AgentResult(response, updated);
    }

    public String execute(String userQuery) {
        return agent.chat(userQuery);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
