package com.eventlab.event.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name="events")

public class Event {
	@Id
	@GeneratedValue(strategy= GenerationType.IDENTITY)
	@Setter(AccessLevel.NONE)
	private Long idEvent;

	@Column(name = "title" , nullable = false , unique=true)
	private String title;

	@Column(name = "description", length=1000)

	private String description;

	@Column(name = "event_date" , nullable = false)
	private LocalDateTime eventDate;

	@Column(name = "location" , nullable = false)
	private String location;

	@Column(name = "max_seats" , nullable = false)
	@Min(value= 1 )
	private Long maxSeats;

	public Event(String title, String description, LocalDateTime eventDate, String location, Long maxSeats) {
		this.title = title;
		this.description = description;
		this.eventDate = eventDate;
		this.location = location;
		this.maxSeats = maxSeats;
	}
}
