package com.n703.api.dto.external;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * DTO para dados diários retornados pelo Open-Meteo Weather API.
 */
public class OpenMeteoDailyDTO {

    private List<String> time;

    @JsonProperty("temperature_2m_max")
    private List<Double> temperature2mMax;

    @JsonProperty("temperature_2m_min")
    private List<Double> temperature2mMin;

    private List<Integer> weathercode;

    public List<String> getTime() { return time; }
    public void setTime(List<String> time) { this.time = time; }

    public List<Double> getTemperature2mMax() { return temperature2mMax; }
    public void setTemperature2mMax(List<Double> temperature2mMax) { this.temperature2mMax = temperature2mMax; }

    public List<Double> getTemperature2mMin() { return temperature2mMin; }
    public void setTemperature2mMin(List<Double> temperature2mMin) { this.temperature2mMin = temperature2mMin; }

    public List<Integer> getWeathercode() { return weathercode; }
    public void setWeathercode(List<Integer> weathercode) { this.weathercode = weathercode; }
}
