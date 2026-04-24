package com.saqib.eventmanagement.repository;

import com.saqib.eventmanagement.entity.User;
import com.saqib.eventmanagement.enums.Role;
import com.saqib.eventmanagement.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByRole(Role role);

    List<User> findByRoleAndStatus(Role role, UserStatus status);
}