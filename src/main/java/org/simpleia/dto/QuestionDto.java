package org.simpleia.dto;

import lombok.Data;

@Data
public class QuestionDto {

    private String message;

    private boolean meteo;
    private boolean projet;
    private boolean date;
    private String provider;
    private String model;

}
