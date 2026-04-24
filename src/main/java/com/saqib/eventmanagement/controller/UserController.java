package com.saqib.eventmanagement.controller;

import com.saqib.eventmanagement.dto.BookingRequest;
import com.saqib.eventmanagement.dto.ProfileUpdateRequest;
import com.saqib.eventmanagement.entity.User;
import com.saqib.eventmanagement.service.BookingService;
import com.saqib.eventmanagement.service.EventService;
import com.saqib.eventmanagement.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final EventService eventService;
    private final BookingService bookingService;

    public UserController(UserService userService,
                          EventService eventService,
                          BookingService bookingService) {
        this.userService = userService;
        this.eventService = eventService;
        this.bookingService = bookingService;
    }

    @GetMapping("/dashboard")
    public String userDashboard(Authentication authentication, Model model) {
        String email = authentication.getName();
        User user = userService.findByEmail(email);

        model.addAttribute("user", user);
        model.addAttribute("events", eventService.getApprovedEvents());
        model.addAttribute("bookings", bookingService.getUserBookings(email));

        return "user/dashboard";
    }

    @GetMapping("/events")
    public String browseEvents(Model model) {
        model.addAttribute("events", eventService.getApprovedEvents());
        return "user/events";
    }

    @GetMapping("/bookings")
    public String myBookings(Authentication authentication, Model model) {
        String email = authentication.getName();
        model.addAttribute("bookings", bookingService.getUserBookings(email));
        return "user/bookings";
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        String email = authentication.getName();
        model.addAttribute("user", userService.findByEmail(email));
        return "user/profile";
    }

    @GetMapping("/profile/edit")
    public String editProfile(Authentication authentication, Model model) {
        User user = userService.findByEmail(authentication.getName());
        ProfileUpdateRequest request = new ProfileUpdateRequest();
        request.setName(user.getName());
        request.setPhone(user.getPhone());
        model.addAttribute("profileUpdateRequest", request);
        return "user/profile-edit";
    }

    @PostMapping("/profile/edit")
    public String updateProfile(@ModelAttribute ProfileUpdateRequest request,
                                Authentication authentication,
                                Model model) {
        try {
            userService.updateProfile(authentication.getName(), request);
            return "redirect:/user/profile?updated";
        } catch (Exception e) {
            model.addAttribute("profileUpdateRequest", request);
            model.addAttribute("error", e.getMessage());
            return "user/profile-edit";
        }
    }

    @GetMapping("/events/{eventId}")
    public String viewEventDetails(@PathVariable Long eventId, Model model) {
        model.addAttribute("event", eventService.getEventById(eventId));
        model.addAttribute("bookingRequest", new BookingRequest());
        return "user/event-details";
    }

    @PostMapping("/events/{eventId}/book")
    public String bookEvent(@PathVariable Long eventId,
                            @ModelAttribute BookingRequest bookingRequest,
                            Authentication authentication,
                            Model model) {
        try {
            BigDecimal amount = bookingService.calculateAmount(eventId, bookingRequest);
            model.addAttribute("event", eventService.getEventById(eventId));
            model.addAttribute("seats", bookingRequest.getSeats());
            model.addAttribute("amount", amount);
            return "user/payment";
        } catch (Exception e) {
            model.addAttribute("event", eventService.getEventById(eventId));
            model.addAttribute("bookingRequest", bookingRequest);
            model.addAttribute("error", e.getMessage());
            return "user/event-details";
        }
    }

    @PostMapping("/events/{eventId}/pay")
    public String payForEvent(@PathVariable Long eventId,
                              @RequestParam Integer seats,
                              @RequestParam String cardholderName,
                              @RequestParam String cardNumber,
                              @RequestParam String expiry,
                              @RequestParam String cvv,
                              Authentication authentication,
                              Model model) {
        BookingRequest bookingRequest = new BookingRequest();
        bookingRequest.setSeats(seats);

        try {
            validateFakePayment(cardholderName, cardNumber, expiry, cvv);
            bookingService.bookEvent(eventId, bookingRequest, authentication.getName());
            return "redirect:/user/bookings?success";
        } catch (Exception e) {
            var event = eventService.getEventById(eventId);
            BigDecimal amount = event.getPrice().multiply(BigDecimal.valueOf(seats));
            model.addAttribute("event", event);
            model.addAttribute("seats", seats);
            model.addAttribute("amount", amount);
            model.addAttribute("error", e.getMessage());
            return "user/payment";
        }
    }

    private void validateFakePayment(String cardholderName, String cardNumber, String expiry, String cvv) {
        String digitsOnlyCard = cardNumber == null ? "" : cardNumber.replaceAll("\\s+", "");
        String digitsOnlyCvv = cvv == null ? "" : cvv.replaceAll("\\s+", "");

        if (cardholderName == null || cardholderName.isBlank()) {
            throw new RuntimeException("Cardholder name is required");
        }

        if (!digitsOnlyCard.matches("\\d{12,19}")) {
            throw new RuntimeException("Enter a valid test card number");
        }

        if (expiry == null || !expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            throw new RuntimeException("Expiry must be in MM/YY format");
        }

        if (!digitsOnlyCvv.matches("\\d{3,4}")) {
            throw new RuntimeException("Enter a valid CVV");
        }
    }

    @PostMapping("/bookings/{bookingId}/cancel")
    public String cancelBooking(@PathVariable Long bookingId, Authentication authentication) {
        bookingService.cancelUserBooking(bookingId, authentication.getName());
        return "redirect:/user/bookings?cancelled";
    }
}
