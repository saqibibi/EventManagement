package com.saqib.eventmanagement.controller;

import com.saqib.eventmanagement.service.BookingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/admin")
    public String allBookings(Model model) {
        model.addAttribute("bookings", bookingService.getAllBookings());
        return "admin/bookings";
    }

    @GetMapping("/event/{eventId}")
    public String bookingsByEvent(@PathVariable Long eventId, Model model) {
        model.addAttribute("bookings", bookingService.getBookingsByEvent(eventId));
        return "organizer/bookings";
    }

    @PostMapping("/{bookingId}/cancel")
    public String cancelBooking(@PathVariable Long bookingId) {
        bookingService.cancelBooking(bookingId);
        return "redirect:/user/bookings?cancelled";
    }
}