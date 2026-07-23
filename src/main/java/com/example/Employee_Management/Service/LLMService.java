package com.example.Employee_Management.Service;

import java.time.Duration;
import java.util.*;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class LLMService {

    // Store chat history
    private List<String> chatHistory = new ArrayList<>();

    // ⚡ Reusable RestTemplate with timeout
    private final RestTemplate restTemplate;

    public LLMService(RestTemplateBuilder builder) {
        this.restTemplate = builder
                .setConnectTimeout(Duration.ofSeconds(5))
                .setReadTimeout(Duration.ofSeconds(120))   // 2 minutes
                .build();
    }

    public String callLLM(String userInput) {

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 🧠 Add user input
            chatHistory.add("User: " + userInput);

            // ⚡ Limit history to last 5 messages
            StringBuilder fullPrompt = new StringBuilder();
            int start = Math.max(0, chatHistory.size() - 5);
            for (int i = start; i < chatHistory.size(); i++) {
                fullPrompt.append(chatHistory.get(i)).append("\n");
            }

            // 🔥 Request body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "phi3");             // ⚡ Fast model
            requestBody.put("prompt", fullPrompt.toString());
            requestBody.put("stream", false);
            requestBody.put("num_predict", 100);          // ⚡ Limit output

            HttpEntity<Map<String, Object>> entity =
                    new HttpEntity<>(requestBody, headers);

            // 🚀 Call Ollama
            ResponseEntity<String> response = restTemplate.exchange(
                    "http://localhost:11434/api/generate",
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            // 🔍 Parse response
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> jsonMap =
                    mapper.readValue(response.getBody(), Map.class);

            String aiResponse = jsonMap.get("response").toString().trim();

            // 🧠 Add AI response
            chatHistory.add("AI: " + aiResponse);

            return aiResponse;

        } catch (Exception e) {
            log.error("Error while calling LLM service", e);
            return "Error: " + e.getMessage();
        }
    }

    // 🔄 Optional: Reset chat
    public void resetChat() {
        chatHistory.clear();
    }
}