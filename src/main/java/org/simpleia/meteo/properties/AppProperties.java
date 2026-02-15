package org.simpleia.meteo.properties;


import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {


    private String repertoireDonnees;

    private MeteoProperties meteo;

    public String getRepertoireDonnees() {
        return repertoireDonnees;
    }

    public void setRepertoireDonnees(String repertoireDonnees) {
        this.repertoireDonnees = repertoireDonnees;
    }

    public MeteoProperties getMeteo() {
        return meteo;
    }

    public void setMeteo(MeteoProperties meteo) {
        this.meteo = meteo;
    }

}
