package be.hfb.assistant;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.model.anthropic.AnthropicChatModel;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;

import java.nio.file.Path;
import java.util.List;

public class Main {

    private static final String DEFAULT_MODEL = "claude-sonnet-5-5";
    private static final Path DOCUMENTS_FOLDER = Path.of("documents");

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

        List<Document> documents;
        try {
            documents = KnowledgeBase.loadDocuments(DOCUMENTS_FOLDER);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }
        System.out.println("Loaded " + documents.size() + " documents. Building the knowledge base...");
        ContentRetriever contentRetriever = KnowledgeBase.createContentRetriever(documents);

        // AiServices creates an object that implements our Assistant interface.
        // The content retriever adds the relevant document chunks to every question (RAG).
        Assistant assistant = AiServices.builder(Assistant.class)
                .chatModel(model)
                .contentRetriever(contentRetriever)
                .build();

        String question = "How much money do I get back per kilometre when I use my own car?";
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
