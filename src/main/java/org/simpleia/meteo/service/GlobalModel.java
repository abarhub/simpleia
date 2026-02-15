package org.simpleia.meteo.service;


import org.simpleia.meteo.model.MeteoGlobalModel;

import java.time.LocalDateTime;

public class GlobalModel {


    private MeteoGlobalModel meteoGlobalModel;

    private LocalDateTime dateMajMeteo;


    public MeteoGlobalModel getMeteoGlobalModel() {
        return meteoGlobalModel;
    }

    public void setMeteoGlobalModel(MeteoGlobalModel meteoGlobalModel) {
        this.meteoGlobalModel = meteoGlobalModel;
    }

    public LocalDateTime getDateMajMeteo() {
        return dateMajMeteo;
    }

    public void setDateMajMeteo(LocalDateTime dateMajMeteo) {
        this.dateMajMeteo = dateMajMeteo;
    }
}
