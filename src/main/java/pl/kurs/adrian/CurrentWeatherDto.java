package pl.kurs.adrian;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CurrentWeatherDto(@JsonProperty("temperature_2m") Double temperature,
                                @JsonProperty("wind_speed_10m") Double windSpeed) {
}
