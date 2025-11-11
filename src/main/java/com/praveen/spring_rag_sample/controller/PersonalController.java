package com.praveen.spring_rag_sample.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@RestController
@RequestMapping("/personal")
public class PersonalController {

    private final ChatClient chatClient;

    public PersonalController(ChatClient chatClient){
        this.chatClient = chatClient;
    }

    @GetMapping("/info")
    public ResponseEntity<String> getPersonalInfo(
            @RequestParam("query") String query,
            @RequestHeader("username") String username
    ) {
        String answer = chatClient
                .prompt()
                .advisors(advisorSpec ->
                        advisorSpec.param(
                                CONVERSATION_ID,
                                username
                        ))
                .user(query)
                .call()
                .content();
        return ResponseEntity.ok(answer);
    }
}
