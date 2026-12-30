package pl.kurs.adrian;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeoDto(String lat, String lng) {
}
