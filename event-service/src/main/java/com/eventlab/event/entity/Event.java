package com.eventlab.event.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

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

	@Column(name = "title" , nullable = false)
	private String title;

	@Column(name = "description")
	private String description;

	@Column(name = "event_date" , nullable = false)
	private Date eventDate;

	@Column(name = "location" , nullable = false)
	private String location;

	@Column(name = "max_seats" , nullable = false)
	@Min(value= 1 )
	private Long maxSeats;


}
