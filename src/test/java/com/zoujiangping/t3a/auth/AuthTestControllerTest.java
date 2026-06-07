package com.zoujiangping.t3a.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.util.AssertionErrors.assertNotNull;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc // 自动配置 MockMvc
public class AuthTestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // 注入 Jackson 的 ObjectMapper 用于解析 JSON
    @Autowired
    private ObjectMapper objectMapper;

    // 登录获取Token
    public String testLogin() throws Exception {
        // 1. 通过 MockMvc 发起登录请求（在 Web 上下文中执行 StpUtil.login）
        MvcResult loginResult = mockMvc.perform(post("/test/login-simple"))
                .andExpect(status().isOk())
                .andReturn();

        // 2. 解析返回的 JSON，提取 Token
        JsonNode jsonNode = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String token = jsonNode.get("data").asText();
        // 断言匹配器（status(), content(), jsonPath()）
        assertNotNull("登录成功但未能提取到 Token", token);

        return "Bearer "+ token;
    }

    @Test
    public void testPerm() throws Exception {
        // 模拟发送 GET 请求，并断言返回状态码是否为 200
        mockMvc.perform(get("/test/test-perm")
                .header("Authorization", testLogin()))
               .andExpect(status().isOk())
               .andExpect( content().string("权限校验通过"));
    }

    @Test
    public void testRole() throws Exception {
        mockMvc.perform(get("/test/test-role")
                .header("Authorization", testLogin()))
               .andExpect(status().isOk())
               .andExpect(content().string("角色校验通过"));
    }
}
