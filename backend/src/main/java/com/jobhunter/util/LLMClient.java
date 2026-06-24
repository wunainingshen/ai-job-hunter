package com.jobhunter.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * LLM API客户端
 * 支持OpenAI兼容接口（OpenAI、Claude、国产大模型等）
 */
@Slf4j
@Component
public class LLMClient {

    @Value("${llm.api-key}")
    private String apiKey;

    @Value("${llm.base-url:https://api.openai.com/v1}")
    private String baseUrl;

    @Value("${llm.model:gpt-3.5-turbo}")
    private String model;

    @Value("${llm.max-tokens:2000}")
    private Integer maxTokens;

    @Value("${llm.temperature:0.7}")
    private Double temperature;

    @Value("${llm.timeout:60}")
    private Integer timeout;

    private RestTemplate restTemplate;

    @PostConstruct
    public void init() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10000);  // 连接超时10秒
        factory.setReadTimeout(120000);  // 读取超时120秒（LLM响应可能较慢）
        this.restTemplate = new RestTemplate(factory);
    }

    /**
     * 发送聊天请求
     */
    public String chat(String systemPrompt, String userMessage) {
        return chat(systemPrompt, userMessage, model, temperature, maxTokens);
    }

    /**
     * 发送聊天请求（自定义参数）
     */
    public String chat(String systemPrompt, String userMessage, String modelName,
                       Double temp, Integer maxTok) {
        List<Map<String, String>> messages = new ArrayList<>();

        if (systemPrompt != null && !systemPrompt.isEmpty()) {
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", systemPrompt);
            messages.add(systemMsg);
        }

        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);
        messages.add(userMsg);

        return chatWithMessages(messages, modelName, temp, maxTok);
    }

    /**
     * 发送多轮对话请求
     */
    public String chatWithMessages(List<Map<String, String>> messages) {
        return chatWithMessages(messages, model, temperature, maxTokens);
    }

    /**
     * 发送多轮对话请求（自定义参数）
     */
    public String chatWithMessages(List<Map<String, String>> messages, String modelName,
                                   Double temp, Integer maxTok) {
        String url = baseUrl.endsWith("/") ? baseUrl + "chat/completions" : baseUrl + "/chat/completions";

        try {
            // 构建请求体
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", modelName);
            requestBody.put("messages", messages);
            requestBody.put("temperature", temp);
            requestBody.put("max_tokens", maxTok);

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            HttpEntity<String> requestEntity = new HttpEntity<>(requestBody.toJSONString(), headers);

            log.info("调用LLM API: model={}, url={}", modelName, url);

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);

            if (response.getStatusCode() != HttpStatus.OK) {
                log.error("LLM API调用失败: statusCode={}, body={}", response.getStatusCode(), response.getBody());
                throw new RuntimeException("LLM API调用失败: HTTP " + response.getStatusCode());
            }

            String responseBody = response.getBody();
            JSONObject jsonResponse = JSON.parseObject(responseBody);
            JSONArray choices = jsonResponse.getJSONArray("choices");
            if (choices != null && !choices.isEmpty()) {
                JSONObject firstChoice = choices.getJSONObject(0);
                JSONObject message = firstChoice.getJSONObject("message");
                String content = message.getString("content");
                // 某些模型（如mimo）将内容放在reasoning_content中
                if (content == null || content.isEmpty()) {
                    content = message.getString("reasoning_content");
                }
                if (content == null || content.isEmpty()) {
                    log.warn("LLM API返回空content，使用默认回复");
                    content = "抱歉，我暂时无法回答这个问题，请换一个问题试试。";
                }
                log.info("LLM API调用成功, response length={}", content.length());
                return content;
            }

            throw new RuntimeException("LLM API返回空结果");
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("LLM API调用异常: {}", e.getMessage(), e);
            throw new RuntimeException("LLM API调用异常: " + e.getMessage(), e);
        }
    }

    /**
     * 解析JSON格式的响应
     */
    public JSONObject parseJsonResponse(String response) {
        if (response == null || response.isEmpty()) {
            throw new RuntimeException("LLM响应为空，无法解析JSON");
        }

        // 尝试直接解析
        try {
            return JSON.parseObject(response);
        } catch (Exception e) {
            // log ignored
        }

        // 尝试提取JSON块（支持 ```json ... ``` 格式）
        try {
            // 先尝试提取代码块中的JSON
            int codeBlockStart = response.indexOf("```json");
            if (codeBlockStart >= 0) {
                codeBlockStart = response.indexOf("\n", codeBlockStart) + 1;
                int codeBlockEnd = response.indexOf("```", codeBlockStart);
                if (codeBlockEnd > codeBlockStart) {
                    String jsonStr = response.substring(codeBlockStart, codeBlockEnd).trim();
                    try {
                        return JSON.parseObject(jsonStr);
                    } catch (Exception e2) {
                        // log ignored
                    }
                }
            }
        } catch (Exception e) {
            // log ignored
        }

        // 尝试找到第一个 { 和最后一个 } 之间的内容
        int startIndex = response.indexOf("{");
        int endIndex = response.lastIndexOf("}");
        if (startIndex >= 0 && endIndex > startIndex) {
            String jsonStr = response.substring(startIndex, endIndex + 1);
            try {
                return JSON.parseObject(jsonStr);
            } catch (Exception e2) {
                log.warn("JSON提取失败，原始响应: {}", response.substring(0, Math.min(200, response.length())));
            }
        }

        throw new RuntimeException("无法解析LLM响应为JSON格式: " +
                response.substring(0, Math.min(100, response.length())));
    }
}
