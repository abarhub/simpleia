package org.simpleia.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigService {


    @Bean
    public ChatClient openAiChatClient(OllamaChatModel chatModel) {
        return ChatClient.create(chatModel);
    }


}
