package org.simpleia.config;

import com.google.genai.Client;
import org.simpleia.meteo.properties.AppProperties;
import org.simpleia.meteo.service.BaseService;
import org.simpleia.meteo.service.MeteoRestService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.ai.model.google.genai.autoconfigure.chat.GoogleGenAiChatProperties;
import org.springframework.ai.model.ollama.autoconfigure.OllamaChatProperties;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class ConfigService {

//    @Bean
//    public ChatClient ollamaClient(OllamaChatModel chatModel) {
//        return ChatClient.create(chatModel);
//    }

//    @Bean
//    @Qualifier("ollamaChatModel")
//    public ChatModel ollamaChatModel(OllamaApi ollamaApi,
//                                     OllamaChatProperties props) {
//        return OllamaChatModel.builder()
//                .ollamaApi(ollamaApi)
////                .defaultOptions(
////                        OllamaOptions.builder()
////                                .model(props.getOptions().getModel())
////                                .build()
//                //)
//                .build();
//    }

//    @Bean
//    @Qualifier("googleChatModel")
//    public ChatModel googleGenAiChatModel(GoogleGenAiApi googleGenAiApi,
//                                          GoogleGenAiChatProperties props) {
//        return GoogleGenAiChatModel.builder()
//                .googleGenAiApi(googleGenAiApi)
//                .defaultOptions(
//                        GoogleGenAiChatOptions.builder()
//                                .model(props.getOptions().getModel())
//                                .build()
//                )
//                .build();
//    }

//    @Bean
//    public GoogleGenAiChatModel googleChatModel(
//            //GoogleGenAiApi googleGenAiApi
//    ) {
//        Client genAiClient = Client.builder()
//                .apiKey(System.getenv("GOOGLE_API_KEY"))
//                .build();
//
//        var chatModel = new GoogleGenAiChatModel(genAiClient,
//                GoogleGenAiChatOptions.builder()
//                        .model(GoogleGenAiChatModel.ChatModel.GEMINI_2_0_FLASH)
//                        .temperature(0.4)
//                        .build());
//
//
////        GoogleGenAiChatModel model = GoogleGenAiChatModel.builder()
////                .genAiClient(genAiClient)
//////                .defaultOptions(options)
//////                .toolCallingManager(toolManager)
////                .build();
//
//
//        //return new GoogleGenAiChatModel(googleGenAiApi);
//
//        return chatModel;
//    }

//    @Bean
//    public ChatClient googleChatClient(GoogleGenAiChatModel chatModel) {
//        return ChatClient.create(chatModel);
//    }

    @Bean
    public BaseService baseService(AppProperties appProperties) {
        return new BaseService(appProperties.getRepertoireDonnees());
    }

    @Bean
    public MeteoRestService meteoRestService(AppProperties appProperties, RestClient.Builder restClientBuilder) {
        RestClient restClient = restClientBuilder.baseUrl(appProperties.getMeteo().getUrl()).build();
        RestClientAdapter adapter = RestClientAdapter.create(restClient);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();

        return factory.createClient(MeteoRestService.class);
    }
}
