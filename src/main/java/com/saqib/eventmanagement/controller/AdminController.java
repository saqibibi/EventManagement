package com.saqib.eventmanagement.controller;

import com.saqib.eventmanagement.enums.Role;
import com.saqib.eventmanagement.service.BookingService;
import com.saqib.eventmanagement.service.EventService;
import com.saqib.eventmanagement.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final EventService eventService;
    private final BookingService bookingService;

    public AdminController(UserService userService,
                           EventService eventService,
                           BookingService bookingService) {
        this.userService = userService;
        this.eventService = eventService;
        this.bookingService = bookingService;
    }

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("users", userService.getAllUsersByRole(Role.USER));
        model.addAttribute("organizers", userService.getAllUsersByRole(Role.ORGANIZER));
        model.addAttribute("pendingOrganizers", userService.getPendingOrganizers());
        model.addAttribute("pendingEvents", eventService.getPendingEvents());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        model.addAttribute("users", userService.getAllUsersByRole(Role.USER));
        model.addAttribute("organizers", userService.getAllUsersByRole(Role.ORGANIZER));
        return "admin/users";
    }

    @GetMapping("/approvals")
    public String approvalsPage(Model model) {
        model.addAttribute("pendingOrganizers", userService.getPendingOrganizers());
        model.addAttribute("pendingEvents", eventService.getPendingEvents());
        return "admin/approvals";
    }

    @PostMapping("/organizers/{userId}/approve")
    public String approveOrganizer(@PathVariable Long userId) {
        userService.approveOrganizer(userId);
        return "redirect:/admin/approvals?organizerApproved";
    }

    @PostMapping("/organizers/{userId}/reject")
    public String rejectOrganizer(@PathVariable Long userId) {
        userService.rejectOrganizer(userId);
        return "redirect:/admin/approvals?organizerRejected";
    }

    @PostMapping("/events/{eventId}/approve")
    public String approveEvent(@PathVariable Long eventId) {
        eventService.approveEvent(eventId);
        return "redirect:/admin/approvals?eventApproved";
    }

    @PostMapping("/events/{eventId}/reject")
    public String rejectEvent(@PathVariable Long eventId) {
        eventService.rejectEvent(eventId);
        return "redirect:/admin/approvals?eventRejected";
    }

    @GetMapping("/bookings")
    public String viewBookings(Model model) {
        model.addAttribute("bookings", bookingService.getAllBookings());
        return "admin/bookings";
    }
}
