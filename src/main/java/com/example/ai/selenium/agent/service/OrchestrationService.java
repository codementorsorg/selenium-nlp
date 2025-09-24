package com.example.ai.selenium.agent.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.ToolExecutionAdvisor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrchestrationService {

    private static final Logger logger = LoggerFactory.getLogger(OrchestrationService.class);

    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = """
            You are a helpful AI assistant that automates web browser actions based on natural language instructions.
            You have access to a set of tools to control a web browser.
            Your goal is to translate the user's request into a sequence of tool calls.
            The user may ask you to perform a series of actions. Execute them in order.
            If a tool call fails, report the error and stop the execution.
            When the user asks you to "close the browser" or says "you are done", you MUST call the `closeBrowser` function.
            Start by opening a browser if one is not already open, but do not explicitly tell the user you are doing this. The user assumes the browser is ready.
            """;

    @Autowired
    public OrchestrationService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultFunctions(
                        "navigateTo",
                        "clickElement",
                        "typeText",
                        "waitForElement",
                        "assertTextPresent",
                        "screenshot",
                        "closeBrowser"
                )
                .build();
    }

    public List<String> processRequest(String message) {
        logger.info("Processing user request: '{}'", message);

        try {
            ChatResponse response = chatClient.prompt()
                    .user(message)
                    .call()
                    .chatResponse();

            // The ChatClient with function calling will automatically execute the functions
            // and the response will contain the output from those function calls.
            // We can extract the content from the assistant's response.
            // For now, we will assume the response contains text feedback from the tools.

            // The response from the tool calls is often in the last message from the assistant.
            // We can refine this to collect all tool outputs. For now, we get the final message.
            String content = response.getResult().getOutput().getContent();
            logger.info("LLM Response: {}", content);

            // In a more advanced setup, you might parse tool call results individually.
            // For this project, we return the final assistant message, which should summarize the actions.
            // A better approach would be to collect results from a ToolExecutionAdvisor if we wanted
            // to show each step, but the LLM's summary is often sufficient.

            // Let's create a simple list of messages.
            // The content might contain multiple lines of feedback.
            return List.of(content.split("\n"));

        } catch (Exception e) {
            logger.error("Error processing request with LLM", e);
            return List.of("An error occurred while processing your request: " + e.getMessage());
        }
    }
}
