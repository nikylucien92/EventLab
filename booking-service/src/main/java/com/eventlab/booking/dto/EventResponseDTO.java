package com.eventlab.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

 @Getter
 @Setter
 @NoArgsConstructor
 @AllArgsConstructor

 public class EventResponseDTO {
     private Long id;
     private String title;
     private String description;
     private LocalDateTime eventDate;
     private String location;
     private Integer maxSeats;
 }
