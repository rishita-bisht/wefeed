package com.wefeed.repository;

import com.wefeed.model.FoodDonation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoodDonationRepository extends JpaRepository<FoodDonation, Long> {
    List<FoodDonation> findByStatus(String status);
    List<FoodDonation> findByDonorId(Long donorId);
}
