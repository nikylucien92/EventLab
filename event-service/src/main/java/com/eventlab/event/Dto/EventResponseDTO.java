package com.eventlab.event.Dto;

import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class EventResponseDTO {
	private Long idEvent;
	private String title;
	private String description;
	private LocalDateTime eventDate;
	private String location;
	private Long maxSeats;

}
