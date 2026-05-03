package freddy.sop.supportassistant.config;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RagConfig {

    @Bean
    EmbeddingModel embeddingModel(
            OpenAiProperties properties,
            @Value("${rag.embedding.model:text-embedding-3-small}") String modelName
    ) {
        OpenAiEmbeddingModel.OpenAiEmbeddingModelBuilder builder = OpenAiEmbeddingModel.builder()
                .apiKey(properties.apiKeyOrThrow())
                .modelName(modelName);

        if (properties.maxRetries() != null) {
            builder.maxRetries(properties.maxRetries());
        }

        return builder.build();
    }

    @Bean
    EmbeddingStore<TextSegment> embeddingStore(
            EmbeddingModel embeddingModel,
            @Value("${rag.document-path:docs/faq.txt}") String documentPath,
            @Value("${rag.chunk.max-segment-size:500}") int maxSegmentSize,
            @Value("${rag.chunk.overlap:50}") int overlap
    ) {
        Document document = ClassPathDocumentLoader.loadDocument(documentPath);
        DocumentSplitter splitter = DocumentSplitters.recursive(maxSegmentSize, overlap);
        EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

        EmbeddingStoreIngestor.builder()
                .documentSplitter(splitter)
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build()
                .ingest(document);

        System.out.println("Document ingested into embedding store");

        return embeddingStore;
    }

    @Bean
    ContentRetriever contentRetriever(
            EmbeddingStore<TextSegment> embeddingStore,
            EmbeddingModel embeddingModel,
            @Value("${rag.retriever.max-results:3}") int maxResults,
            @Value("${rag.retriever.min-score:0.6}") double minScore
    ) {
        System.out.println("Creating ContentRetriever with maxResults=" + maxResults + " and minScore=" + minScore);
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(maxResults)
                .minScore(minScore)
                .build();
    }
}
