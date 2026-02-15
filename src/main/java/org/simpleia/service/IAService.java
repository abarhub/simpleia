package org.simpleia.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@Service
public class IAService {

    private final ChatClient chatClient;

    private final OllamaChatModel chatModel;

    public IAService(ChatClient chatClient, OllamaChatModel chatModel) {
        this.chatClient = chatClient;
        this.chatModel = chatModel;
    }

    public String executeRequete(String message) {

        log.info("appel llm : {}", message);

        var debut = Instant.now();

        String response = ChatClient.create(chatModel)
                .prompt(message)
//                .tools(meteoTools)
                .call()
                .content();


        var fin = Instant.now();

        log.info("res: {}", response);

        log.info("durée d'execution: {}", Duration.between(debut, fin));

        return response;
    }



}
