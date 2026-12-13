package be.hfb.assistant;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KnowledgeBaseTest {

    private static final Path REAL_DOCUMENTS = Path.of("documents");

    @Test
    void loadsEveryFileAndRemembersItsName(@TempDir Path folder) throws IOException {
        Files.writeString(folder.resolve("first.md"), "First test document.");
        Files.writeString(folder.resolve("second.md"), "Second test document.");

        List<Document> documents = KnowledgeBase.loadDocuments(folder);

        assertEquals(2, documents.size());
        List<String> fileNames = documents.stream()
                .map(document -> document.metadata().getString(Document.FILE_NAME))
                .sorted()
                .toList();
        assertEquals(List.of("first.md", "second.md"), fileNames);
    }

    @Test
    void throwsClearErrorWhenFolderIsMissing(@TempDir Path folder) {
        Path missing = folder.resolve("does-not-exist");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> KnowledgeBase.loadDocuments(missing));
        assertTrue(error.getMessage().contains("Documents folder not found"));
    }

    @Test
    void everyRealDocumentIsMarkedAsFictional() {
        List<Document> documents = KnowledgeBase.loadDocuments(REAL_DOCUMENTS);

        assertEquals(5, documents.size());
        for (Document document : documents) {
            assertTrue(document.text().contains("Fictional sample document"),
                    "Missing disclaimer in " + document.metadata().getString(Document.FILE_NAME));
        }
    }

    // Uses the local embedding model only, so this test needs no API key and no internet.
    @Test
    void retrieverFindsTheExpenseProcedureForAMileageQuestion() {
        ContentRetriever retriever = KnowledgeBase.createContentRetriever(KnowledgeBase.loadDocuments(REAL_DOCUMENTS));

        List<Content> results = retriever.retrieve(
                Query.from("How much do I get back per kilometre when I use my own car?"));

        assertFalse(results.isEmpty());
        String bestMatch = results.get(0).textSegment().metadata().getString(Document.FILE_NAME);
        assertEquals("expense-reimbursement-procedure.md", bestMatch);
    }
}
