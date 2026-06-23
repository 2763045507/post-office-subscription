package com.pos.service;

import java.util.List;
import java.util.Map;

public interface ChatbotService {

    Map<String, Object> processMessage(String message, Long subscriberId);

    List<Map<String, String>> getFrequentlyAskedQuestions();
}