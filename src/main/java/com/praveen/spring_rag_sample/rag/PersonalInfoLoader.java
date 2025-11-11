package com.praveen.spring_rag_sample.rag;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PersonalInfoLoader {

    @Value("classpath:Praveen.pdf")
    Resource personalInfo;

    private final VectorStore vectorStore;

    public PersonalInfoLoader(@Qualifier("ragVectorStore") VectorStore vectorStore){
        this.vectorStore = vectorStore;
    }

    @PostConstruct
    public void loadPersonalInfo(){
        TikaDocumentReader documentReader = new TikaDocumentReader(personalInfo);
        List<Document> documents = documentReader.get();
        TokenTextSplitter textSplitter = TokenTextSplitter
                .builder()
                .withChunkSize(100)
                .withMaxNumChunks(1000)
                .build();
        vectorStore.add(textSplitter.split(documents));
    }
}
