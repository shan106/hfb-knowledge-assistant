package be.hfb.assistant;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.anthropic.AnthropicChatModel;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.Result;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * Starts the application: connects to Claude, builds the knowledge base and runs the console chat.
 */
public class Main {

    private static final String DEFAULT_MODEL = "claude-sonnet-5-5";
    private static final Path DOCUMENTS_FOLDER = Path.of("documents");
    // How many messages (questions and answers together) the assistant remembers.
    private static final int MEMORY_SIZE = 10;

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
        System.out.println("Building the knowledge base...");
        ContentRetriever contentRetriever = KnowledgeBase.createContentRetriever(documents);

        // AiServices creates an object that implements our Assistant interface.
        // The content retriever adds the relevant document chunks to every question (RAG).
        // The chat memory sends the last messages along, so follow-up questions work.
        Assistant assistant = AiServices.builder(Assistant.class)
                .chatModel(model)
                .contentRetriever(contentRetriever)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(MEMORY_SIZE))
                .build();

        chatLoop(assistant, documents.size(), modelName);
    }

    private static void chatLoop(Assistant assistant, int documentCount, String modelName) {
        System.out.println();
        System.out.println("=== HFB Knowledge Assistant ===");
        System.out.println("Knowledge base: " + documentCount + " documents | Model: " + modelName);
        System.out.println("Ask a question about the HFB governance documents. Type 'exit' to quit.");

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("\nYou: ");
            if (!scanner.hasNextLine()) {
                break; // no more input, for example when the input stream is closed
            }
            String question = scanner.nextLine().trim();

            if (question.equalsIgnoreCase("exit")) {
                break;
            }
            if (question.isEmpty()) {
                continue;
            }

            try {
                Result<String> result = assistant.chat(question);
                String answer = result.content();
                System.out.println("Assistant: " + answer);

                // Only show sources when the answer really came from the documents.
                if (!answer.startsWith(Assistant.NOT_FOUND_ANSWER)) {
                    String sources = SourceFormatter.format(result.sources());
                    if (!sources.isEmpty()) {
                        System.out.println(sources);
                    }
                }
            } catch (RuntimeException e) {
                // For example a wrong API key, an unknown model name or no internet connection.
                System.out.println("Error while contacting Claude: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }
}
