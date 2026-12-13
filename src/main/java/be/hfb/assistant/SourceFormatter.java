package be.hfb.assistant;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.rag.content.Content;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Turns the document chunks that were used for an answer into a readable list of sources.
 */
public class SourceFormatter {

    /**
     * Returns the file names of the sources, without duplicates and in the order they were found.
     */
    public static List<String> fileNames(List<Content> sources) {
        // A LinkedHashSet removes duplicates but keeps the original order (most relevant first).
        Set<String> names = new LinkedHashSet<>();
        for (Content source : sources) {
            String fileName = source.textSegment().metadata().getString(Document.FILE_NAME);
            if (fileName != null) {
                names.add(fileName);
            }
        }
        return new ArrayList<>(names);
    }

    /**
     * Returns a line such as "Sources: a.md, b.md", or an empty string when there are no sources.
     */
    public static String format(List<Content> sources) {
        List<String> names = fileNames(sources);
        if (names.isEmpty()) {
            return "";
        }
        return "Sources: " + String.join(", ", names);
    }
}
