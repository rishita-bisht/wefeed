package com.wefeed.controller;

import com.wefeed.model.User;
import com.wefeed.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        // Check if email already exists
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("{\"error\": \"Email already registered\"}");
        }

        // Save new user
        User savedUser = userRepository.save(user);
        return ResponseEntity.ok(new LoginResponse(savedUser.getId(), savedUser.getName(), savedUser.getEmail(), savedUser.getUserType()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Optional<User> user = userRepository.findByEmail(request.getEmail());

        if (user.isEmpty()) {
            return ResponseEntity.badRequest().body("{\"error\": \"User not found\"}");
        }

        User foundUser = user.get();
        if (!foundUser.getPassword().equals(request.getPassword())) {
            return ResponseEntity.badRequest().body("{\"error\": \"Invalid password\"}");
        }

        return ResponseEntity.ok(new LoginResponse(foundUser.getId(), foundUser.getName(), foundUser.getEmail(), foundUser.getUserType()));
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isEmpty()) {
            return ResponseEntity.badRequest().body("{\"error\": \"User not found\"}");
        }
        return ResponseEntity.ok(user.get());
    }

    // Inner classes for request/response
    public static class LoginRequest {
        public String email;
        public String password;

        public String getEmail() {
            return email;
        }

        public String getPassword() {
            return password;
        }
    }

    public static class LoginResponse {
        public Long id;
        public String name;
        public String email;
        public String userType;

        public LoginResponse(Long id, String name, String email, String userType) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.userType = userType;
        }
    }
}
