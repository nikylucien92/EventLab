package com.eventlab.event.repository;

import com.eventlab.event.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository <Event, Long>{


}
