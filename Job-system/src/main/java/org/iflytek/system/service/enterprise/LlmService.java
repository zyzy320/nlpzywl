package org.iflytek.system.service.enterprise;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 大模型调用服务（OpenAI 兼容协议）
 * -------------------------------------------------------------
 * 默认对接讯飞星火（spark-api-open.xf-yun.com），
 * 任何兼容 OpenAI /chat/completions 协议的服务都能用，
 * 只需在 application.yml 改 llm.base-url / api-key / model 三项。
 * api-key 为空时 isEnabled()=false，由调用方走兜底逻辑。
 *
 * @author ruoyi
 */
@Service
public class LlmService
{
    private static final Logger log = LoggerFactory.getLogger(LlmService.class);

    @Value("${llm.base-url:}")
    private String baseUrl;

    @Value("${llm.api-key:}")
    private String apiKey;

    @Value("${llm.model:}")
    private String model;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 是否已配置可用的大模型 */
    public boolean isEnabled()
    {
        return apiKey != null && !apiKey.isBlank() && baseUrl != null && !baseUrl.isBlank();
    }

    /**
     * 单轮对话
     *
     * @param systemPrompt 系统提示词（角色设定）
     * @param userPrompt   用户提示词（任务内容）
     * @return 模型返回的文本内容
     */
    public String chat(String systemPrompt, String userPrompt)
    {
        if (!isEnabled())
        {
            throw new RuntimeException("大模型未配置（application.yml 中 llm.api-key 为空）");
        }

        // 带超时的 HTTP 客户端：连接 5 秒，读取 60 秒（大模型生成较慢）
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(60));
        RestClient client = RestClient.builder().requestFactory(factory).build();

        try
        {
            // 组装 OpenAI 兼容请求体
            Map<String, Object> body = new HashMap<>();
            body.put("model", model);
            body.put("messages", List.of(
                    Map.of("role", "system", "content", systemPrompt),
                    Map.of("role", "user", "content", userPrompt)
            ));
            body.put("temperature", 0.7);

            String url = baseUrl.endsWith("/") ? baseUrl + "chat/completions" : baseUrl + "/chat/completions";
            String responseText = client.post()
                    .uri(url)
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(objectMapper.writeValueAsString(body))
                    .retrieve()
                    .body(String.class);

            // 解析 choices[0].message.content
            JsonNode root = objectMapper.readTree(responseText);
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            if (content.isMissingNode() || content.asText().isBlank())
            {
                throw new RuntimeException("大模型返回内容为空");
            }
            return content.asText();
        }
        catch (RuntimeException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            log.error("调用大模型失败", e);
            throw new RuntimeException("调用大模型失败：" + e.getMessage(), e);
        }
    }
}
