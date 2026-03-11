package org.iflytek.web.controller.teacher;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class TeacherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testSubmitScoreEndpointExists() throws Exception {
        // 验证 /teacher/review/score 接口是否存在
        // 预期返回 401 Unauthorized (未登录) 或 400 Bad Request (参数错误)
        // 如果返回 404 Not Found，则说明接口路径配置错误
        mockMvc.perform(MockMvcRequestBuilders.post("/teacher/review/score")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    if (status == 404) {
                        throw new AssertionError("接口 /teacher/review/score 不存在 (404)");
                    }
                });
    }
}
