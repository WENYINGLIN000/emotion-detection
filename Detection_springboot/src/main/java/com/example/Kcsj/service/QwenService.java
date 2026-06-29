
package com.example.Kcsj.service;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QwenService {

    @Value("${qwen.api.key}")
    private String qwenApiKey;

    @Value("${qwen.api.url:https://api.siliconflow.cn/v1/chat/completions}")
    private String qwenUrl;

    /**
     * 调用Qwen API获取回复
     * @param messages 对话消息列表
     * @param model 模型名称
     * @param maxTokens 最大token数
     * @param temperature 温度参数
     * @return AI回复内容
     */
    public String qwenRequest(List<Map<String, String>> messages, 
                             String model, 
                             int maxTokens, 
                             double temperature) {
        try {
            // 构建请求体
            Map<String, Object> payload = new HashMap<>();
            payload.put("model", model);
            payload.put("messages", messages);
            payload.put("stream", false);
            payload.put("max_tokens", maxTokens);
            payload.put("temperature", temperature);
            payload.put("top_p", 0.7);
            payload.put("top_k", 50);
            payload.put("frequency_penalty", 0.5);

            // 发送请求
            HttpResponse response = HttpRequest.post(qwenUrl)
                .header("Authorization", "Bearer " + qwenApiKey)
                .header("Content-Type", "application/json")
                .body(JSONUtil.toJsonStr(payload))
                .execute();

            // 解析响应
            if (response.isOk()) {
                JSONObject jsonResponse = JSONUtil.parseObj(response.body());
                return jsonResponse.getByPath("choices[0].message.content", String.class);
            } else {
                return "Error: Unable to get response from AI service";
            }
        } catch (Exception e) {
            return "Request Error: " + e.getMessage();
        }
    }

    /**
     * 使用默认参数调用Qwen API
     * @param userMessage 用户消息
     * @return AI回复内容
     */
    public String chat(String userMessage) {
        List<Map<String, String>> messages = new ArrayList<>();

        // 添加系统提示
        Map<String, String> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", "你是一位专业的心理咨询师，擅长倾听和理解大学生的心理问题，并提供专业的建议和支持。请以温暖、同理心和专业的态度回应用户。");
        messages.add(systemMessage);

        // 添加用户消息
        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);
        messages.add(userMsg);

        // 使用默认参数调用API
        return qwenRequest(messages, "Qwen/Qwen2.5-14B-Instruct", 512, 0.7);
    }
}
