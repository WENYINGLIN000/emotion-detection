package com.example.Kcsj.controller;

import com.example.Kcsj.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
@RequestMapping("/chat")
public class ChatController {

    private static final String QWEN_URL = "https://api.siliconflow.cn/v1/chat/completions";

    @Value("${qwen.api.key}")
    private String qwenApiKey;

    private final RestTemplate restTemplate;

    public ChatController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * AI心理咨询师对话接口
     */
    @PostMapping
    public Result<?> chat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        String username = request.get("username");

        // 生成AI回复
        String reply = generateReply(message, username);

        Map<String, Object> response = new HashMap<>();
        response.put("reply", reply);

        return Result.success(response);
    }

    /**
     * 生成AI回复
     */
    private String generateReply(String message, String username) {
        // 构建请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(qwenApiKey);

        // 构建消息列表
        List<Map<String, String>> messages = new ArrayList<>();

        // 添加系统消息
        Map<String, String> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", "你是一个专业的心理咨询师，擅长倾听和提供建议。");
        messages.add(systemMessage);

        // 添加用户消息
        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", message);
        messages.add(userMessage);

        // 构建请求体
        Map<String, Object> payload = new HashMap<>();
        payload.put("model", "Qwen/Qwen2.5-14B-Instruct");
        payload.put("messages", messages);
        payload.put("stream", false);
        payload.put("max_tokens", 512);
        payload.put("temperature", 0.7);
        payload.put("top_p", 0.7);
        payload.put("top_k", 50);
        payload.put("frequency_penalty", 0.5);
        Map<String, String> responseFormat = new HashMap<>();
        responseFormat.put("type", "text");
        payload.put("response_format", responseFormat);

        // 发送请求
        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(payload, headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    QWEN_URL,
                    HttpMethod.POST,
                    requestEntity,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");

                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> firstChoice = choices.get(0);
                    Map<String, String> messageMap = (Map<String, String>) firstChoice.get("message");
                    return messageMap.get("content");
                }
            }

            return "抱歉，我现在无法回复。请稍后再试。";
        } catch (Exception e) {
            return "请求出错: " + e.getMessage();
        }
    }
}
