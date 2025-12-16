package com.wefeed.backend.repository;

import com.wefeed.backend.model.User;
import com.wefeed.backend.model.User.UserType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Find user by username
    Optional<User> findByUsername(String username);

    // Find user by email
    Optional<User> findByEmail(String email);

    // Find all users by type
    List<User> findByUserType(UserType userType);

    // Check if username exists
    boolean existsByUsername(String username);

    // Check if email exists
    boolean existsByEmail(String email);

    // Find verified NGOs only
    List<User> findByUserTypeAndIsVerified(UserType userType, Boolean isVerified);
}