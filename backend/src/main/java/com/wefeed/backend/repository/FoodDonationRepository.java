package com.wefeed.backend.repository;

import com.wefeed.backend.model.FoodDonation;
import com.wefeed.backend.model.FoodDonation.DonationStatus;
import com.wefeed.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FoodDonationRepository extends JpaRepository<FoodDonation, Long> {

    List<FoodDonation> findByDonor(User donor);

    List<FoodDonation> findByStatus(DonationStatus status);

    List<FoodDonation> findByStatusOrderByCreatedAtDesc(DonationStatus status);

    List<FoodDonation> findByClaimedByNgo(User ngo);

    List<FoodDonation> findByExpiryTimeBeforeAndStatus(LocalDateTime time, DonationStatus status);

    List<FoodDonation> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime date);
}
