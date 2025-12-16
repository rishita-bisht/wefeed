package com.wefeed.controller;

import com.wefeed.model.FoodDonation;
import com.wefeed.model.User;
import com.wefeed.repository.FoodDonationRepository;
import com.wefeed.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/donations")
@CrossOrigin(origins = "*")
public class FoodDonationController {
    @Autowired
    private FoodDonationRepository donationRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/available")
    public ResponseEntity<List<FoodDonation>> getAvailableDonations() {
        List<FoodDonation> donations = donationRepository.findByStatus("AVAILABLE");
        return ResponseEntity.ok(donations);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDonation(@PathVariable Long id) {
        Optional<FoodDonation> donation = donationRepository.findById(id);
        if (donation.isEmpty()) {
            return ResponseEntity.badRequest().body("Donation not found");
        }
        return ResponseEntity.ok(donation.get());
    }

    @PostMapping
    public ResponseEntity<?> createDonation(@RequestBody FoodDonation donation) {
        try {
            donation.setStatus("AVAILABLE");
            donation.setCreatedAt(LocalDateTime.now());
            FoodDonation saved = donationRepository.save(donation);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("{\"error\": \"Error creating donation: " + e.getMessage() + "\"}");
        }
    }

    @GetMapping("/donor/{donorId}")
    public ResponseEntity<List<FoodDonation>> getDonorDonations(@PathVariable Long donorId) {
        List<FoodDonation> donations = donationRepository.findByDonorId(donorId);
        return ResponseEntity.ok(donations);
    }

    @PutMapping("/{id}/claim")
    public ResponseEntity<?> claimDonation(@PathVariable Long id, @RequestBody ClaimRequest request) {
        Optional<FoodDonation> donation = donationRepository.findById(id);
        if (donation.isEmpty()) {
            return ResponseEntity.badRequest().body("{\"error\": \"Donation not found\"}");
        }

        FoodDonation food = donation.get();
        if (!food.getStatus().equals("AVAILABLE")) {
            return ResponseEntity.badRequest().body("{\"error\": \"Donation is not available\"}");
        }

        food.setStatus("CLAIMED");
        food.setClaimedBy(request.ngoName);
        food.setClaimedAt(LocalDateTime.now());
        FoodDonation updated = donationRepository.save(food);
        return ResponseEntity.ok(updated);
    }

    public static class ClaimRequest {
        public String ngoName;

        public String getNgoName() {
            return ngoName;
        }
    }
}
