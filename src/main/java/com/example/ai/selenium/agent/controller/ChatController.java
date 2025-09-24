package com.example.ai.selenium.agent.controller;

import com.example.ai.selenium.agent.service.OrchestrationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
public class ChatController {

    private final OrchestrationService orchestrationService;

    public ChatController(OrchestrationService orchestrationService) {
        this.orchestrationService = orchestrationService;
    }

    @PostMapping("/chat")
    public ChatResponse sendMessage(@RequestBody ChatRequest request) {
        List<String> responses = orchestrationService.processRequest(request.message());

        // Let's check for screenshots in the response and format them
        List<ResponseMessage> formattedResponses = responses.stream()
            .map(text -> {
                if (text.toLowerCase().contains("screenshot taken and saved as:")) {
                    String fileName = text.substring(text.toLowerCase().indexOf(":") + 1).trim();
                    return new ResponseMessage("screenshot", "/screenshots/" + fileName);
                }
                return new ResponseMessage("text", text);
            })
            .collect(Collectors.toList());

        return new ChatResponse(formattedResponses);
    }

    // --- Request and Response Records ---

    public record ChatRequest(String message) {}

    public record ChatResponse(List<ResponseMessage> messages) {}

    public record ResponseMessage(String type, String content) {}
}
