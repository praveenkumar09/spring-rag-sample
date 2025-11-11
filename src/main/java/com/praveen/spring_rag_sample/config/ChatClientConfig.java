package com.praveen.spring_rag_sample.config;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.VectorStoreChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.qdrant.QdrantVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.Resource;

import java.util.function.Function;

@Configuration
public class ChatClientConfig {


    @Value("classpath:/promptTemplates/systemPromptTemplate.st")
    Resource systemPromptTemplate;

    @Value("${spring.ai.vectorstore.qdrant.host}")
    private String qdrantHost;

    @Value("${spring.ai.vectorstore.qdrant.port}")
    private int qdrantPort;


    @Bean
    @Qualifier("chatMemoryVectorStore")
    public VectorStore chatMemoryVectorStore(
            QdrantClient qdrantClient,
            EmbeddingModel embeddingModel
    ){
        return QdrantVectorStore
                .builder(qdrantClient,embeddingModel)
                .collectionName("chatMemory")
                .initializeSchema(true)
                .build();
    }


    @Bean
    @Primary
    @Qualifier("ragVectorStore")
    public VectorStore ragVectorStore(
            QdrantClient qdrantClient,
            EmbeddingModel embeddingModel
    ){
        return QdrantVectorStore
                .builder(qdrantClient,embeddingModel)
                .collectionName("doc_store")
                .initializeSchema(true)
                .build();
    }


    @Bean
    public ChatClient chatClient(
            ChatClient.Builder builder,
            ChatMemory chatMemory,
            @Qualifier("chatMemoryVectorStore") VectorStore chatMemoryVectorStore,
            @Qualifier("ragVectorStore") VectorStore ragVectorStore
    ) {
        return builder
                .defaultAdvisors(
                        createVectorChatMemory().apply(chatMemoryVectorStore),
                        createChatMemoryAdvisor().apply(chatMemory),
                        createRAGAdvisor().apply(ragVectorStore),
                        new SimpleLoggerAdvisor()
                )
                .defaultSystem(systemPromptTemplate)
                .build();
    }


    public Function<VectorStore, VectorStoreChatMemoryAdvisor> createVectorChatMemory(){
        return vectorStore -> VectorStoreChatMemoryAdvisor
                .builder(vectorStore)
                .defaultTopK(8)
                .build();
    }


    public Function<ChatMemory, MessageChatMemoryAdvisor> createChatMemoryAdvisor() {
        return chatMemory -> MessageChatMemoryAdvisor
                .builder(chatMemory)
                .build();
    }

    public Function<VectorStore, RetrievalAugmentationAdvisor> createRAGAdvisor(){
        return vectorStore -> RetrievalAugmentationAdvisor
                .builder()
                .documentRetriever(VectorStoreDocumentRetriever
                        .builder()
                        .vectorStore(vectorStore)
                        .topK(3)
                        .similarityThreshold(0.5)
                        .build()
                )
                .build();
    }
}
