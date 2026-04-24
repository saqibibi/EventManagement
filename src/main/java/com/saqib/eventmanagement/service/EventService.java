package com.saqib.eventmanagement.service;

import com.saqib.eventmanagement.dto.EventDTO;
import com.saqib.eventmanagement.entity.Event;
import com.saqib.eventmanagement.entity.User;
import com.saqib.eventmanagement.enums.EventStatus;
import com.saqib.eventmanagement.enums.Role;
import com.saqib.eventmanagement.enums.UserStatus;
import com.saqib.eventmanagement.repository.EventRepository;
import com.saqib.eventmanagement.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final BookingService bookingService;

    public EventService(EventRepository eventRepository,
                        UserRepository userRepository,
                        FileStorageService fileStorageService,
                        BookingService bookingService) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.bookingService = bookingService;
    }

    public Event createEvent(EventDTO dto, String organizerEmail) {
        User organizer = userRepository.findByEmail(organizerEmail)
                .orElseThrow(() -> new RuntimeException("Organizer not found"));

        if (organizer.getRole() != Role.ORGANIZER || organizer.getStatus() != UserStatus.APPROVED) {
            throw new RuntimeException("Only approved organizers can create events");
        }

        Event event = Event.builder()
                .title(dto.getTitle())
                .eventDate(dto.getEventDate())
                .eventTime(dto.getEventTime())
                .location(dto.getLocation())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .totalSeats(dto.getTotalSeats())
                .availableSeats(dto.getTotalSeats())
                .bannerImagePath(fileStorageService.storeEventBanner(dto.getBannerImage()))
                .status(EventStatus.PENDING)
                .organizer(organizer)
                .build();

        return eventRepository.save(event);
    }

    public List<Event> getApprovedEvents() {
        return eventRepository.findByStatus(EventStatus.APPROVED);
    }

    public List<Event> getPendingEvents() {
        return eventRepository.findByStatus(EventStatus.PENDING);
    }

    public List<Event> getOrganizerEvents(String organizerEmail) {
        User organizer = userRepository.findByEmail(organizerEmail)
                .orElseThrow(() -> new RuntimeException("Organizer not found"));

        return eventRepository.findByOrganizer(organizer);
    }

    public Event getEventById(Long eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
    }

    public void approveEvent(Long eventId) {
        Event event = getEventById(eventId);
        event.setStatus(EventStatus.APPROVED);
        eventRepository.save(event);
    }

    public void rejectEvent(Long eventId) {
        Event event = getEventById(eventId);
        event.setStatus(EventStatus.REJECTED);
        eventRepository.save(event);
    }

    public void deleteEvent(Long eventId) {
        Event event = getEventById(eventId);

        if (bookingService.eventHasBookings(event)) {
            cancelEvent(eventId, "ORGANIZER");
            return;
        }

        eventRepository.delete(event);
    }

    public void cancelOrDeleteOrganizerEvent(Long eventId, String organizerEmail) {
        Event event = getEventById(eventId);

        if (!event.getOrganizer().getEmail().equals(organizerEmail)) {
            throw new RuntimeException("You can manage only your own events");
        }

        deleteEvent(eventId);
    }

    public void cancelEvent(Long eventId, String cancelledBy) {
        Event event = getEventById(eventId);

        if (event.getStatus() == EventStatus.CANCELLED) {
            throw new RuntimeException("Event is already cancelled");
        }

        event.setStatus(EventStatus.CANCELLED);
        event.setAvailableSeats(0);
        eventRepository.save(event);
        bookingService.cancelConfirmedBookingsForEvent(event, cancelledBy);
    }
}
