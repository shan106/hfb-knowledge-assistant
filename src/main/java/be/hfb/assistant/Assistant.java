package be.hfb.assistant;

/**
 * The AI Service of the application.
 * We only declare what we want to ask; LangChain4j generates the implementation
 * that turns this method call into a request to the language model.
 */
public interface Assistant {

    String chat(String question);
}
