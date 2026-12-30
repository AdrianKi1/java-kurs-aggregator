package pl.kurs.adrian;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CountryDto(CountryNameDto name, List<String> capital, Long population) {
}
