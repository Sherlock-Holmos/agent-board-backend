package com.holmes.aiservice;

import com.holmes.aiservice.agent.TodoAgent;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AgentApplicationTests {

    @Autowired
    private TodoAgent todoAgent;

    @Test
    @Disabled("Requires external todo-service and LLM endpoint")
    void testTodoAgent() {
        String response = todoAgent.execute(1L, "帮我新增一个待办：明天提交周报，优先级高", "", false, false).response();
        System.out.println("Agent响应：\n" + response);
    }
}