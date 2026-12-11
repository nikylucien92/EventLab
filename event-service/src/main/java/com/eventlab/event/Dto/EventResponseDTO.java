package com.eventlab.event.Dto;

import lombok.*;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class EventResponseDTO {
	private Long idEvent;
	private String title;
	private String description;
	private Date eventDate;
	private String location;
	private Long maxSeats;

}
