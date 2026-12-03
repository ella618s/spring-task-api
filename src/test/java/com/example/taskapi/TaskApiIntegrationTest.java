package com.example.taskapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // 註冊一個全新使用者並登入，回傳 token
    private String registerAndLogin() throws Exception {
        String body = "{\"username\":\"user-" + UUID.randomUUID() + "\",\"password\":\"123456\"}";

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        String json = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Matcher m = Pattern.compile("\"token\":\"([^\"]+)\"").matcher(json);
        assertTrue(m.find());
        return m.group(1);
    }

    @Test
    void tasksWithoutToken_returns401() throws Exception {
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void duplicateRegister_returns409() throws Exception {
        String body = "{\"username\":\"dup-" + UUID.randomUUID() + "\",\"password\":\"123456\"}";

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void createTaskWithBlankTitle_returns400() throws Exception {
        String token = registerAndLogin();

        mockMvc.perform(post("/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"done\":false}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").value("標題不可為空"));
    }

    @Test
    void userCannotAccessOthersTask_returns404() throws Exception {
        String ownerToken = registerAndLogin();
        String otherToken = registerAndLogin();

        String created = mockMvc.perform(post("/tasks")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"私人任務\",\"done\":false}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Matcher m = Pattern.compile("\"id\":(\\d+)").matcher(created);
        assertTrue(m.find());
        String id = m.group(1);

        // 本人看得到
        mockMvc.perform(get("/tasks/" + id)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk());

        // 別人看不到
        mockMvc.perform(get("/tasks/" + id)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());
    }
}