package com.eventlab.event.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventRequestDTO {

	@NotBlank(message = "Il titolo è obbligatorio")
	@Size(max = 100, message = "Il titolo non può superare 100 caratteri")
	private String title;

	private String description;

	@NotNull(message = "La data dell'evento è obbligatoria")
	private LocalDateTime eventDate;

	@NotBlank(message = "La località è obbligatoria")
	private String location;

	@NotNull(message = "La capienza è obbligatoria")
	@Positive(message = "La capienza deve essere maggiore di zero")
	private Long maxSeats;

}
