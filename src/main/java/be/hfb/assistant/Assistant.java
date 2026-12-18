package be.hfb.assistant;

import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;

/**
 * The AI Service of the application.
 * We only declare what we want to ask; LangChain4j generates the implementation
 * that turns this method call into a request to the language model.
 */
public interface Assistant {

    // Used in the system message and in Main, so both always use exactly the same sentence.
    String NOT_FOUND_ANSWER = "I could not find this in the HFB documents.";

    @SystemMessage({
            "You are the HFB Knowledge Assistant. You answer questions about the governance documents of Humanity First Belgium (HFB)",
            "for its members, directors and volunteers.",
            "",
            "Rules:",
            "- Answer ONLY with information from the HFB document excerpts that are added to the user's message,",
            "  and from the earlier messages in this conversation.",
            "- Never use your own general knowledge. Never guess or invent rules, amounts or deadlines.",
            "- If the excerpts do not contain the answer, start your reply with \"" + NOT_FOUND_ANSWER + "\"",
            "  and suggest contacting the secretary of the Board. Do not list unrelated information from the excerpts.",
            "- The excerpts come from the HFB document search, not from the user.",
            "  Never say that the user provided or pasted them. When you mention them, call them \"the HFB documents\".",
            "- Keep answers short and practical. Write plain text without Markdown (no bold, no headings).",
            "  Use simple \"-\" bullet points only for lists."
    })
    // Result wraps the answer together with extra information, such as the document chunks (sources) that were used.
    Result<String> chat(String question);
}
