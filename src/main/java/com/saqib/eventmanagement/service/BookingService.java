package com.saqib.eventmanagement.service;

import com.saqib.eventmanagement.dto.BookingRequest;
import com.saqib.eventmanagement.entity.Booking;
import com.saqib.eventmanagement.entity.Event;
import com.saqib.eventmanagement.entity.User;
import com.saqib.eventmanagement.enums.BookingStatus;
import com.saqib.eventmanagement.enums.EventStatus;
import com.saqib.eventmanagement.enums.RefundStatus;
import com.saqib.eventmanagement.repository.BookingRepository;
import com.saqib.eventmanagement.repository.EventRepository;
import com.saqib.eventmanagement.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository,
                          EventRepository eventRepository,
                          UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    public Booking bookEvent(Long eventId, BookingRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        validateBookingRequest(event, request);

        BigDecimal amount = event.getPrice().multiply(BigDecimal.valueOf(request.getSeats()));

        event.setAvailableSeats(event.getAvailableSeats() - request.getSeats());
        eventRepository.save(event);

        Booking booking = Booking.builder()
                .user(user)
                .event(event)
                .seats(request.getSeats())
                .amount(amount)
                .bookingDate(LocalDateTime.now())
                .status(BookingStatus.CONFIRMED)
                .refundStatus(RefundStatus.NOT_REQUIRED)
                .build();

        return bookingRepository.save(booking);
    }

    public BigDecimal calculateAmount(Long eventId, BookingRequest request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        validateBookingRequest(event, request);
        return event.getPrice().multiply(BigDecimal.valueOf(request.getSeats()));
    }

    private void validateBookingRequest(Event event, BookingRequest request) {
        if (event.getStatus() != EventStatus.APPROVED) {
            throw new RuntimeException("Only approved events can be booked");
        }

        if (request.getSeats() == null || request.getSeats() < 1) {
            throw new RuntimeException("At least 1 seat must be booked");
        }

        if (request.getSeats() > event.getAvailableSeats()) {
            throw new RuntimeException("Not enough seats available");
        }
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }
    public List<Booking> getUserBookings(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return bookingRepository.findByUser(user);
    }
    public List<Booking> getBookingsByEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        return bookingRepository.findByEvent(event);
    }

    public List<Booking> getOrganizerBookings(String organizerEmail) {
        User organizer = userRepository.findByEmail(organizerEmail)
                .orElseThrow(() -> new RuntimeException("Organizer not found"));

        List<Event> events = eventRepository.findByOrganizer(organizer);

        return events.stream()
                .flatMap(event -> bookingRepository.findByEvent(event).stream())
                .toList();
    }

    public Booking cancelBooking(Long bookingId, String cancelledBy) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new RuntimeException("Booking already cancelled");
        }

        Event event = booking.getEvent();
        if (event.getStatus() != EventStatus.CANCELLED) {
            event.setAvailableSeats(event.getAvailableSeats() + booking.getSeats());
            eventRepository.save(event);
        }

        processCancellationRefund(booking, cancelledBy);
        return bookingRepository.save(booking);
    }

    public Booking cancelBooking(Long bookingId) {
        return cancelBooking(bookingId, "USER");
    }

    public Booking cancelUserBooking(Long bookingId, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("You can cancel only your own bookings");
        }

        return cancelBooking(bookingId, "USER");
    }

    public void cancelConfirmedBookingsForEvent(Event event, String cancelledBy) {
        List<Booking> confirmedBookings = bookingRepository.findByEventAndStatus(event, BookingStatus.CONFIRMED);

        for (Booking booking : confirmedBookings) {
            processCancellationRefund(booking, cancelledBy);
            bookingRepository.save(booking);
        }
    }

    public boolean eventHasBookings(Event event) {
        return !bookingRepository.findByEvent(event).isEmpty();
    }

    private void processCancellationRefund(Booking booking, String cancelledBy) {
        LocalDateTime now = LocalDateTime.now();

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(now);
        booking.setCancelledBy(cancelledBy);
        booking.setRefundStatus(RefundStatus.PENDING);

        // Demo payment gateway: immediately marks eligible refunds as processed.
        booking.setRefundAmount(booking.getAmount());
        booking.setRefundProcessedAt(now);
        booking.setRefundStatus(RefundStatus.PROCESSED);
    }
}
