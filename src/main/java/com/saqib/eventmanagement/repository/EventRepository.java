package com.saqib.eventmanagement.repository;

import com.saqib.eventmanagement.entity.Event;
import com.saqib.eventmanagement.entity.User;
import com.saqib.eventmanagement.enums.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByStatus(EventStatus status);

    List<Event> findByOrganizer(User organizer);
}