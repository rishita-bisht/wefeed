package com.wefeed.controller;

import com.wefeed.model.FoodRequest;
import com.wefeed.repository.FoodRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/requests")
@CrossOrigin(origins = "*")
public class FoodRequestController {
    @Autowired
    private FoodRequestRepository requestRepository;

    @PostMapping
    public ResponseEntity<?> createRequest(@RequestBody FoodRequest request) {
        try {
            request.setStatus("PENDING");
            request.setCreatedAt(LocalDateTime.now());
            FoodRequest saved = requestRepository.save(request);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("{\"error\": \"Error creating request: " + e.getMessage() + "\"}");
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<FoodRequest>> getUserRequests(@PathVariable Long userId) {
        List<FoodRequest> requests = requestRepository.findByUserId(userId);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRequest(@PathVariable Long id) {
        Optional<FoodRequest> request = requestRepository.findById(id);
        if (request.isEmpty()) {
            return ResponseEntity.badRequest().body("Request not found");
        }
        return ResponseEntity.ok(request.get());
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approveRequest(@PathVariable Long id, @RequestBody ApprovalRequest request) {
        Optional<FoodRequest> foodRequest = requestRepository.findById(id);
        if (foodRequest.isEmpty()) {
            return ResponseEntity.badRequest().body("{\"error\": \"Request not found\"}");
        }

        FoodRequest food = foodRequest.get();
        food.setStatus("APPROVED");
        food.setApprovedBy(request.ngoName);
        food.setApprovedAt(LocalDateTime.now());
        FoodRequest updated = requestRepository.save(food);

        return ResponseEntity.ok(updated);
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<?> rejectRequest(@PathVariable Long id) {
        Optional<FoodRequest> foodRequest = requestRepository.findById(id);
        if (foodRequest.isEmpty()) {
            return ResponseEntity.badRequest().body("{\"error\": \"Request not found\"}");
        }

        FoodRequest food = foodRequest.get();
        food.setStatus("REJECTED");
        FoodRequest updated = requestRepository.save(food);

        return ResponseEntity.ok(updated);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<FoodRequest>> getRequestsByStatus(@PathVariable String status) {
        List<FoodRequest> requests = requestRepository.findByStatus(status);
        return ResponseEntity.ok(requests);
    }

    public static class ApprovalRequest {
        public String ngoName;

        public String getNgoName() {
            return ngoName;
        }
    }
}
