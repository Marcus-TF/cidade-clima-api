package com.n703.api.dto.external;

/**
 * DTO para a resposta da API de Clima do Open-Meteo.
 * Endpoint: GET https://api.open-meteo.com/v1/forecast
 */
public class OpenMeteoWeatherDTO {

    private Double latitude;
    private Double longitude;
    private String timezone;
    private OpenMeteoDailyDTO daily;

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }

    public OpenMeteoDailyDTO getDaily() { return daily; }
    public void setDaily(OpenMeteoDailyDTO daily) { this.daily = daily; }
}
