package com.praveen.spring_rag_sample.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.util.function.Function;

@Configuration
public class ChatClientConfig {


    @Value("classpath:/promptTemplates/systemPromptTemplate.st")
    Resource systemPromptTemplate;

    @Bean
    public ChatClient chatClient(
            ChatClient.Builder builder,
            ChatMemory chatMemory,
            VectorStore vectorStore
    ) {
        return builder
                .defaultAdvisors(
                        createChatMemoryAdvisor().apply(chatMemory),
                        createRAGAdvisor().apply(vectorStore),
                        new SimpleLoggerAdvisor()
                )
                .defaultSystem(systemPromptTemplate)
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
