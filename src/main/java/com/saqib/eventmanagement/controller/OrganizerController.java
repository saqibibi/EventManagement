package com.saqib.eventmanagement.controller;

import com.saqib.eventmanagement.dto.EventDTO;
import com.saqib.eventmanagement.dto.ProfileUpdateRequest;
import com.saqib.eventmanagement.entity.User;
import com.saqib.eventmanagement.enums.UserStatus;
import com.saqib.eventmanagement.service.BookingService;
import com.saqib.eventmanagement.service.EventService;
import com.saqib.eventmanagement.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/organizer")
public class OrganizerController {

    private final EventService eventService;
    private final UserService userService;
    private final BookingService bookingService;

    public OrganizerController(EventService eventService,
                               UserService userService,
                               BookingService bookingService) {
        this.eventService = eventService;
        this.userService = userService;
        this.bookingService = bookingService;
    }

    @GetMapping("/dashboard")
    public String organizerDashboard(Authentication authentication, Model model) {
        String email = authentication.getName();
        User organizer = userService.findByEmail(email);

        if (organizer.getStatus() != UserStatus.APPROVED) {
            model.addAttribute("message", "Your account is not approved yet.");
            return "auth/pending";
        }

        model.addAttribute("organizer", organizer);
        model.addAttribute("events", eventService.getOrganizerEvents(email));
        return "organizer/dashboard";
    }

    @GetMapping("/events")
    public String manageEvents(Authentication authentication, Model model) {
        String email = authentication.getName();
        model.addAttribute("events", eventService.getOrganizerEvents(email));
        return "organizer/manage-events";
    }

    @GetMapping("/events/new")
    public String showCreateEventForm(Model model) {
        model.addAttribute("eventDTO", new EventDTO());
        return "organizer/event-form";
    }

    @PostMapping("/events")
    public String createEvent(@ModelAttribute EventDTO eventDTO,
                              Authentication authentication,
                              Model model) {
        try {
            eventService.createEvent(eventDTO, authentication.getName());
            return "redirect:/organizer/events?created";
        } catch (Exception e) {
            model.addAttribute("eventDTO", eventDTO);
            model.addAttribute("error", e.getMessage());
            return "organizer/event-form";
        }
    }

    @GetMapping("/events/{eventId}")
    public String viewEvent(@PathVariable Long eventId, Model model) {
        model.addAttribute("event", eventService.getEventById(eventId));
        return "organizer/event-details";
    }

    @PostMapping("/events/{eventId}/delete")
    public String deleteEvent(@PathVariable Long eventId, Authentication authentication) {
        eventService.cancelOrDeleteOrganizerEvent(eventId, authentication.getName());
        return "redirect:/organizer/events?deleted";
    }

    @GetMapping("/bookings")
    public String organizerBookings(Authentication authentication, Model model) {
        String email = authentication.getName();
        model.addAttribute("events", eventService.getOrganizerEvents(email));
        model.addAttribute("bookings", bookingService.getOrganizerBookings(email));
        return "organizer/bookings";
    }

    @GetMapping("/profile")
    public String organizerProfile(Authentication authentication, Model model) {
        String email = authentication.getName();
        model.addAttribute("organizer", userService.findByEmail(email));
        return "organizer/profile";
    }

    @GetMapping("/profile/edit")
    public String editOrganizerProfile(Authentication authentication, Model model) {
        User organizer = userService.findByEmail(authentication.getName());
        ProfileUpdateRequest request = new ProfileUpdateRequest();
        request.setName(organizer.getName());
        request.setPhone(organizer.getPhone());
        model.addAttribute("profileUpdateRequest", request);
        return "organizer/profile-edit";
    }

    @PostMapping("/profile/edit")
    public String updateOrganizerProfile(@ModelAttribute ProfileUpdateRequest request,
                                         Authentication authentication,
                                         Model model) {
        try {
            userService.updateProfile(authentication.getName(), request);
            return "redirect:/organizer/profile?updated";
        } catch (Exception e) {
            model.addAttribute("profileUpdateRequest", request);
            model.addAttribute("error", e.getMessage());
            return "organizer/profile-edit";
        }
    }
}
