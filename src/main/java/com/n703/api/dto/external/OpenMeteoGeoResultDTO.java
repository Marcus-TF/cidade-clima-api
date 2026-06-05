package com.n703.api.dto.external;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO para um resultado da API de Geocoding do Open-Meteo.
 */
public class OpenMeteoGeoResultDTO {

    private Long id;
    private String name;
    private Double latitude;
    private Double longitude;
    private String country;
    private String admin1;

    @JsonProperty("country_code")
    private String countryCode;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getAdmin1() { return admin1; }
    public void setAdmin1(String admin1) { this.admin1 = admin1; }

    public String getCountryCode() { return countryCode; }
    public void setCountryCode(String countryCode) { this.countryCode = countryCode; }
}
