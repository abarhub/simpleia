package org.simpleia.service;

import com.google.genai.Client;
import lombok.extern.slf4j.Slf4j;
import org.simpleia.dto.QuestionDto;
import org.simpleia.tools.DateTimeTools;
import org.simpleia.tools.MeteoTools;
import org.simpleia.tools.ProjetTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

@Slf4j
@Service
public class IAService {

//    private final ChatClient chatClient;

    private final OllamaChatModel chatModelOllama;

    private final DateTimeTools dateTimeTools;

    private final MeteoTools meteoTools;

    private final ProjetTools projetTools;

//    private final GoogleGenAiChatModel geminiChatModel;

    private final String googleApiKey;

    private final String googleModel;

//    private final ChatClient ollamaClient;

    private final ChatModel googleChatModel;

    private OllamaChatModel ollamaChatModel;

//    private GoogleGenAiChatModel googleChatModel;

    public IAService(//ChatClient chatClient,
                     OllamaChatModel chatModelOllama, DateTimeTools dateTimeTools,
                     MeteoTools meteoTools, ProjetTools projetTools,
//                     GoogleGenAiChatModel geminiChatModel,
                     @Value("${spring.ai.google.genai.api-key:}")String googleApiKey,
                     @Value("${spring.ai.google.genai.chat.options.model:}")String googleModel,
                     //@Qualifier("ollamaClient") ChatClient ollamaClient,
                     //@Qualifier("googleChatClient") ChatModel googleChatModel,
                     OllamaChatModel ollamaChatModel//,
                     //GoogleGenAiChatModel googleChatModel
    ) {
        //this.chatClient = chatClient;
        this.chatModelOllama = chatModelOllama;
        this.dateTimeTools = dateTimeTools;
        this.meteoTools = meteoTools;
        this.projetTools = projetTools;
//        this.geminiChatModel = geminiChatModel;
        this.googleApiKey = googleApiKey;
        this.googleModel = googleModel;
//        this.ollamaClient = ollamaClient;
        this.googleChatModel = null;//googleChatModel;
        this.ollamaChatModel=ollamaChatModel;
    }

    public String executeRequete(QuestionDto questionDto) {

        log.info("appel llm : {}", questionDto);

        var debut = Instant.now();

        ChatClient chatClient = null;
        boolean erreur = false;
        String response = null;

        if (Objects.equals(questionDto.getProvider(), "ollama")) {
            chatClient=ChatClient.builder(ollamaChatModel)
                    .defaultOptions(OllamaChatOptions.builder()
                            .model(questionDto.getModel())
                            .build())
                    .build();

            //chatClient = ChatClient.create(chatModelOllama);

            //OllamaOptions.builder().withModel(modelName).build()

        } else if (Objects.equals(questionDto.getProvider(), "gemini")&&false) {
//            chatClient = ChatClient.create(geminiChatModel);

//            Client genAiClient = Client.builder()
//                    .apiKey(System.getenv("GOOGLE_API_KEY"))
//                    .build();
            chatClient=ChatClient.builder(googleChatModel).defaultOptions(GoogleGenAiChatOptions.builder().model(questionDto.getModel()).build()).build();

//            ToolCallingManager toolCallingManager=ToolCallingManager.builder()
//                    .build();

//            RetryTemplate retryTemplate = new RetryTemplate();

//            var chatModel = new GoogleGenAiChatModel(genAiClient,
//                    GoogleGenAiChatOptions.builder()
//                            .model(questionDto.getModel())
//
//                            //.temperature(0.4)
//                            .build(),
//                    toolCallingManager,retryTemplate);

        } else {
            erreur = true;
            response = "Erreur pour le provider : " + questionDto.getProvider();
        }


        if (!erreur) {
            var res = chatClient.prompt(questionDto.getMessage());

            if (questionDto.isDate()) {
                res = res.tools(dateTimeTools);
            }
            if (questionDto.isMeteo()) {
                res = res.tools(meteoTools);
            }
            if (questionDto.isProjet()) {
                res = res.tools(projetTools);
            }

            response = res
                    .call()
                    .content();
        }

        var fin = Instant.now();

        log.info("res: {}", response);

        log.info("durée d'execution: {}", Duration.between(debut, fin));

        return response;
    }


}
