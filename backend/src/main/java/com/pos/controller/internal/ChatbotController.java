package com.pos.controller.internal;

import com.pos.common.Result;
import com.pos.service.ChatbotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/internal/chatbot")
public class ChatbotController {

    @Autowired
    private ChatbotService chatbotService;

    @PostMapping("/message")
    public Result<Map<String, Object>> sendMessage(@RequestBody Map<String, Object> params) {
        String message = params.get("message") != null ? params.get("message").toString() : "";
        Long subscriberId = params.get("subscriberId") != null ? Long.valueOf(params.get("subscriberId").toString()) : null;

        Map<String, Object> response = chatbotService.processMessage(message, subscriberId);
        return Result.ok(response);
    }

    @GetMapping("/faqs")
    public Result<List<Map<String, String>>> getFaqs() {
        List<Map<String, String>> faqs = chatbotService.getFrequentlyAskedQuestions();
        return Result.ok(faqs);
    }
}