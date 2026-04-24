package com.saqib.eventmanagement.service;

import com.saqib.eventmanagement.dto.RegisterRequest;
import com.saqib.eventmanagement.dto.ProfileUpdateRequest;
import com.saqib.eventmanagement.entity.User;
import com.saqib.eventmanagement.enums.Role;
import com.saqib.eventmanagement.enums.UserStatus;
import com.saqib.eventmanagement.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match");
        }

        Role role = Role.valueOf(request.getRole().toUpperCase());
        if (role == Role.ADMIN) {
            throw new RuntimeException("Admin registration is not allowed");
        }
        UserStatus status = (role == Role.ORGANIZER) ? UserStatus.PENDING : UserStatus.ACTIVE;

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .status(status)
                .build();

        return userRepository.save(user);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User updateProfile(String email, ProfileUpdateRequest request) {
        User user = findByEmail(email);
        user.setName(request.getName());
        user.setPhone(request.getPhone());
        return userRepository.save(user);
    }

    public List<User> getPendingOrganizers() {
        return userRepository.findByRoleAndStatus(Role.ORGANIZER, UserStatus.PENDING);
    }

    public List<User> getAllUsersByRole(Role role) {
        return userRepository.findByRole(role);
    }

    public void approveOrganizer(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Organizer not found"));

        user.setStatus(UserStatus.APPROVED);
        userRepository.save(user);
    }

    public void rejectOrganizer(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Organizer not found"));

        user.setStatus(UserStatus.REJECTED);
        userRepository.save(user);
    }
}
