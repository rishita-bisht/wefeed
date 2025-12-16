package com.wefeed.backend.controller;

import com.wefeed.backend.model.FoodDonation;
import com.wefeed.backend.model.FoodDonation.DonationStatus;
import com.wefeed.backend.model.User;
import com.wefeed.backend.repository.FoodDonationRepository;
import com.wefeed.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/donations")
@CrossOrigin(origins = "*")
public class FoodDonationController {

    @Autowired
    private FoodDonationRepository foodDonationRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<?> createDonation(@RequestBody FoodDonation donation) {
        Map<String, Object> response = new HashMap<>();

        try {
            FoodDonation savedDonation = foodDonationRepository.save(donation);
            response.put("success", true);
            response.put("message", "Donation created successfully");
            response.put("donation", savedDonation);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to create donation: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/available")
    public ResponseEntity<List<FoodDonation>> getAvailableDonations() {
        List<FoodDonation> donations = foodDonationRepository.findByStatusOrderByCreatedAtDesc(DonationStatus.AVAILABLE);
        return ResponseEntity.ok(donations);
    }

    @GetMapping("/donor/{donorId}")
    public ResponseEntity<?> getDonationsByDonor(@PathVariable Long donorId) {
        Optional<User> donor = userRepository.findById(donorId);

        if (donor.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Donor not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        List<FoodDonation> donations = foodDonationRepository.findByDonor(donor.get());
        return ResponseEntity.ok(donations);
    }

    @GetMapping("/ngo/{ngoId}")
    public ResponseEntity<?> getDonationsClaimedByNgo(@PathVariable Long ngoId) {
        Optional<User> ngo = userRepository.findById(ngoId);

        if (ngo.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "NGO not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        List<FoodDonation> donations = foodDonationRepository.findByClaimedByNgo(ngo.get());
        return ResponseEntity.ok(donations);
    }

    @PutMapping("/{donationId}/claim")
    public ResponseEntity<?> claimDonation(@PathVariable Long donationId, @RequestBody Map<String, Long> body) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long ngoId = body.get("ngoId");

            Optional<FoodDonation> donationOpt = foodDonationRepository.findById(donationId);
            Optional<User> ngoOpt = userRepository.findById(ngoId);

            if (donationOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "Donation not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            if (ngoOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "NGO not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            FoodDonation donation = donationOpt.get();
            User ngo = ngoOpt.get();

            if (donation.getStatus() != DonationStatus.AVAILABLE) {
                response.put("success", false);
                response.put("message", "Donation is not available");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            if (!ngo.getIsVerified()) {
                response.put("success", false);
                response.put("message", "NGO is not verified");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }

            donation.setClaimedByNgo(ngo);
            donation.setClaimedAt(LocalDateTime.now());
            donation.setStatus(DonationStatus.CLAIMED);

            FoodDonation updatedDonation = foodDonationRepository.save(donation);

            response.put("success", true);
            response.put("message", "Donation claimed successfully");
            response.put("donation", updatedDonation);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to claim donation: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PutMapping("/{donationId}/status")
    public ResponseEntity<?> updateDonationStatus(@PathVariable Long donationId, @RequestBody Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();

        try {
            String statusStr = body.get("status");
            DonationStatus status = DonationStatus.valueOf(statusStr);

            Optional<FoodDonation> donationOpt = foodDonationRepository.findById(donationId);

            if (donationOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "Donation not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            FoodDonation donation = donationOpt.get();
            donation.setStatus(status);

            FoodDonation updatedDonation = foodDonationRepository.save(donation);

            response.put("success", true);
            response.put("message", "Status updated successfully");
            response.put("donation", updatedDonation);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to update status: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @DeleteMapping("/{donationId}")
    public ResponseEntity<?> deleteDonation(@PathVariable Long donationId) {
        Map<String, Object> response = new HashMap<>();

        try {
            if (!foodDonationRepository.existsById(donationId)) {
                response.put("success", false);
                response.put("message", "Donation not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            foodDonationRepository.deleteById(donationId);

            response.put("success", true);
            response.put("message", "Donation deleted successfully");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to delete donation: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}