package com.wefeed.backend.controller;

import com.wefeed.backend.model.FoodRequest;
import com.wefeed.backend.model.FoodRequest.RequestStatus;
import com.wefeed.backend.model.User;
import com.wefeed.backend.repository.FoodRequestRepository;
import com.wefeed.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/requests")
@CrossOrigin(origins = "*")
public class FoodRequestController {

    @Autowired
    private FoodRequestRepository foodRequestRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<?> createRequest(@RequestBody FoodRequest request) {
        Map<String, Object> response = new HashMap<>();

        try {
            FoodRequest savedRequest = foodRequestRepository.save(request);
            response.put("success", true);
            response.put("message", "Request created successfully");
            response.put("request", savedRequest);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to create request: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getRequestsByUser(@PathVariable Long userId) {
        Optional<User> user = userRepository.findById(userId);

        if (user.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "User not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        List<FoodRequest> requests = foodRequestRepository.findByEndUser(user.get());
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/ngo/{ngoId}")
    public ResponseEntity<?> getRequestsByNgo(@PathVariable Long ngoId) {
        Optional<User> ngo = userRepository.findById(ngoId);

        if (ngo.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "NGO not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        List<FoodRequest> requests = foodRequestRepository.findByNgo(ngo.get());
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/ngo/{ngoId}/pending")
    public ResponseEntity<?> getPendingRequestsForNgo(@PathVariable Long ngoId) {
        Optional<User> ngo = userRepository.findById(ngoId);

        if (ngo.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "NGO not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        List<FoodRequest> requests = foodRequestRepository.findByNgoAndRequestStatusOrderByCreatedAtDesc(
                ngo.get(), RequestStatus.PENDING
        );
        return ResponseEntity.ok(requests);
    }

    @PutMapping("/{requestId}/approve")
    public ResponseEntity<?> approveRequest(@PathVariable Long requestId) {
        Map<String, Object> response = new HashMap<>();

        try {
            Optional<FoodRequest> requestOpt = foodRequestRepository.findById(requestId);

            if (requestOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "Request not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            FoodRequest request = requestOpt.get();
            request.setRequestStatus(RequestStatus.APPROVED);

            FoodRequest updatedRequest = foodRequestRepository.save(request);

            response.put("success", true);
            response.put("message", "Request approved successfully");
            response.put("request", updatedRequest);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to approve request: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PutMapping("/{requestId}/reject")
    public ResponseEntity<?> rejectRequest(@PathVariable Long requestId) {
        Map<String, Object> response = new HashMap<>();

        try {
            Optional<FoodRequest> requestOpt = foodRequestRepository.findById(requestId);

            if (requestOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "Request not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            FoodRequest request = requestOpt.get();
            request.setRequestStatus(RequestStatus.REJECTED);

            FoodRequest updatedRequest = foodRequestRepository.save(request);

            response.put("success", true);
            response.put("message", "Request rejected");
            response.put("request", updatedRequest);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to reject request: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PutMapping("/{requestId}/delivered")
    public ResponseEntity<?> markAsDelivered(@PathVariable Long requestId) {
        Map<String, Object> response = new HashMap<>();

        try {
            Optional<FoodRequest> requestOpt = foodRequestRepository.findById(requestId);

            if (requestOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "Request not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            FoodRequest request = requestOpt.get();
            request.setRequestStatus(RequestStatus.DELIVERED);

            FoodRequest updatedRequest = foodRequestRepository.save(request);

            response.put("success", true);
            response.put("message", "Request marked as delivered");
            response.put("request", updatedRequest);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to mark as delivered: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @DeleteMapping("/{requestId}")
    public ResponseEntity<?> deleteRequest(@PathVariable Long requestId) {
        Map<String, Object> response = new HashMap<>();

        try {
            if (!foodRequestRepository.existsById(requestId)) {
                response.put("success", false);
                response.put("message", "Request not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            foodRequestRepository.deleteById(requestId);

            response.put("success", true);
            response.put("message", "Request deleted successfully");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to delete request: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}