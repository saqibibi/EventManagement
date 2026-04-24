package com.saqib.eventmanagement.repository;

import com.saqib.eventmanagement.entity.Booking;
import com.saqib.eventmanagement.entity.Event;
import com.saqib.eventmanagement.entity.User;
import com.saqib.eventmanagement.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUser(User user);

    List<Booking> findByEvent(Event event);

    List<Booking> findByEventAndStatus(Event event, BookingStatus status);

    List<Booking> findAll();
}
