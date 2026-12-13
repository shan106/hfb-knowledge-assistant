package be.hfb.assistant;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.bgesmallenv15q.BgeSmallEnV15QuantizedEmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Turns the documents folder into a searchable knowledge base for RAG.
 */
public class KnowledgeBase {

    // Maximum size of one chunk, and how much two neighbouring chunks overlap (both in characters).
    private static final int MAX_SEGMENT_SIZE = 500;
    private static final int MAX_OVERLAP = 50;

    // How many chunks are given to Claude per question, and how similar they must be (0 to 1).
    // 0.78 was chosen by measuring the scores of the test questions (see docs/test-questions.md).
    private static final int MAX_RESULTS = 3;
    private static final double MIN_SCORE = 0.78;

    public static List<Document> loadDocuments(Path folder) {
        if (!Files.isDirectory(folder)) {
            throw new IllegalArgumentException("Documents folder not found: " + folder.toAbsolutePath());
        }
        return FileSystemDocumentLoader.loadDocuments(folder, new TextDocumentParser());
    }

    public static ContentRetriever createContentRetriever(List<Document> documents) {
        EmbeddingModel embeddingModel = new BgeSmallEnV15QuantizedEmbeddingModel();
        EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

        // Split every document into chunks, compute an embedding per chunk and store it.
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(DocumentSplitters.recursive(MAX_SEGMENT_SIZE, MAX_OVERLAP))
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();
        ingestor.ingest(documents);

        // For each question: embed the question and return the most similar chunks.
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(MAX_RESULTS)
                .minScore(MIN_SCORE)
                .build();
    }
}
