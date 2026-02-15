package org.simpleia.config;

import org.simpleia.meteo.properties.AppProperties;
import org.simpleia.meteo.service.BaseService;
import org.simpleia.meteo.service.MeteoRestService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class ConfigService {


    @Bean
    public ChatClient openAiChatClient(OllamaChatModel chatModel) {
        return ChatClient.create(chatModel);
    }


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
