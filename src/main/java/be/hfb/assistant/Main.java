package be.hfb.assistant;

import dev.langchain4j.model.anthropic.AnthropicChatModel;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;

public class Main {

    private static final String DEFAULT_MODEL = "claude-sonnet-5-5";

    public static void main(String[] args) {
        String apiKey = System.getenv("ANTHROPIC_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("Error: the environment variable ANTHROPIC_API_KEY is not set.");
            System.out.println("Set it first, for example in PowerShell:");
            System.out.println("    $env:ANTHROPIC_API_KEY = \"your-api-key\"");
            return;
        }

        String modelName = System.getenv("ANTHROPIC_MODEL");
        if (modelName == null || modelName.isBlank()) {
            modelName = DEFAULT_MODEL;
        }

        ChatModel model = AnthropicChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .build();

        // AiServices creates an object that implements our Assistant interface.
        Assistant assistant = AiServices.builder(Assistant.class)
                .chatModel(model)
                .build();

        String question = "In two sentences: what is Retrieval-Augmented Generation?";
        System.out.println("Model:    " + modelName);
        System.out.println("Question: " + question);

        try {
            String answer = assistant.chat(question);
            System.out.println("Answer:   " + answer);
        } catch (RuntimeException e) {
            // For example a wrong API key, an unknown model name or no internet connection.
            System.out.println("Error while contacting Claude: " + e.getMessage());
        }
    }
}
