package pl.kurs.adrian;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserDto(Long id, String name, String email, AddressDto address) {
}
