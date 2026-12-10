package com.eventlab.booking.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;

@Entity
@Table(
        name="bookings",
        uniqueConstraints = {
                @UniqueConstraint(
                        name="uk_booking_event_email",
                        columnNames = {"event_id,participant_email"}
                )
        }
)

@Getter
@Setter
@NoArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(name="event_id",nullable = false)
    private Long eventId;

    @Column(name="participant_name", nullable = false,  length = 100)
    private String participantName;

    @Column(name="participant_email", nullable = false,  length = 255)
    private String participantEmail;

    @Column(name="created_at",nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Booking(Long eventId, String participantName, String participantEmail){
        this.eventId = eventId;
        this.participantName = participantName;
        this.participantEmail = participantEmail;
    }

    @PrePersist
    protected void onCreate(){
        this.createdAt = LocalDateTime.now();
    }

}
