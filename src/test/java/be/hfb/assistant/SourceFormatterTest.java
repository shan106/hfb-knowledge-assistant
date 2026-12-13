package be.hfb.assistant;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.rag.content.Content;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SourceFormatterTest {

    // Builds a fake source chunk, like the ones the content retriever returns.
    private static Content chunkFrom(String fileName) {
        return Content.from(TextSegment.from("some text", Metadata.from(Document.FILE_NAME, fileName)));
    }

    @Test
    void fileNamesRemovesDuplicatesAndKeepsOrder() {
        List<Content> sources = List.of(
                chunkFrom("expenses.md"),
                chunkFrom("conduct.md"),
                chunkFrom("expenses.md"));

        assertEquals(List.of("expenses.md", "conduct.md"), SourceFormatter.fileNames(sources));
    }

    @Test
    void fileNamesSkipsChunksWithoutFileName() {
        List<Content> sources = List.of(
                Content.from(TextSegment.from("text without metadata")),
                chunkFrom("donations.md"));

        assertEquals(List.of("donations.md"), SourceFormatter.fileNames(sources));
    }

    @Test
    void formatJoinsFileNamesOnOneLine() {
        List<Content> sources = List.of(chunkFrom("expenses.md"), chunkFrom("conduct.md"));

        assertEquals("Sources: expenses.md, conduct.md", SourceFormatter.format(sources));
    }

    @Test
    void formatReturnsEmptyStringWithoutSources() {
        assertTrue(SourceFormatter.format(List.of()).isEmpty());
    }
}
