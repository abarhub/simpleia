package org.simpleia.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "chat")
public class ChatProperties {

    private Map<String, List<String>> listeProviders;

    public Map<String, List<String>> getListeProviders() {
        return listeProviders;
    }

    public void setListeProviders(Map<String, List<String>> listeProviders) {
        this.listeProviders = listeProviders;
    }

    @Override
    public String toString() {
        return "ChatProperties{" +
                "listeProviders=" + listeProviders +
                '}';
    }
}
