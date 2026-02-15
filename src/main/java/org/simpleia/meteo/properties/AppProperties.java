package org.simpleia.meteo.properties;


import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {


    private String repertoireDonnees;

    private List<String> repertoireProjets;

    private List<String> repertoireExclusions;

    private MeteoProperties meteo;

    public String getRepertoireDonnees() {
        return repertoireDonnees;
    }

    public void setRepertoireDonnees(String repertoireDonnees) {
        this.repertoireDonnees = repertoireDonnees;
    }

    public List<String> getRepertoireProjets() {
        return repertoireProjets;
    }

    public void setRepertoireProjets(List<String> repertoireProjets) {
        this.repertoireProjets = repertoireProjets;
    }

    public List<String> getRepertoireExclusions() {
        return repertoireExclusions;
    }

    public void setRepertoireExclusions(List<String> repertoireExclusions) {
        this.repertoireExclusions = repertoireExclusions;
    }

    public MeteoProperties getMeteo() {
        return meteo;
    }

    public void setMeteo(MeteoProperties meteo) {
        this.meteo = meteo;
    }

}
