package org.simpleia.service;

import lombok.extern.slf4j.Slf4j;
import org.simpleia.dto.QuestionDto;
import org.simpleia.tools.DateTimeTools;
import org.simpleia.tools.MeteoTools;
import org.simpleia.tools.ProjetTools;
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

    private final DateTimeTools dateTimeTools;

    private final MeteoTools meteoTools;

    private final ProjetTools projetTools;

    public IAService(ChatClient chatClient, OllamaChatModel chatModel, DateTimeTools dateTimeTools,
                     MeteoTools meteoTools, ProjetTools projetTools) {
        this.chatClient = chatClient;
        this.chatModel = chatModel;
        this.dateTimeTools = dateTimeTools;
        this.meteoTools = meteoTools;
        this.projetTools = projetTools;
    }

    public String executeRequete(QuestionDto questionDto) {

        log.info("appel llm : {}", questionDto);

        var debut = Instant.now();

        var res = ChatClient.create(chatModel)
                .prompt(questionDto.getMessage());

        if (questionDto.isDate()) {
            res = res.tools(dateTimeTools);
        }
        if (questionDto.isMeteo()) {
            res = res.tools(meteoTools);
        }
        if (questionDto.isProjet()) {
            res = res.tools(projetTools);
        }

        String response = res
//                .tools(meteoTools)
                .call()
                .content();


        var fin = Instant.now();

        log.info("res: {}", response);

        log.info("durée d'execution: {}", Duration.between(debut, fin));

        return response;
    }


}
