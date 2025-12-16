package com.wefeed.repository;

import com.wefeed.model.FoodRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoodRequestRepository extends JpaRepository<FoodRequest, Long> {
    List<FoodRequest> findByUserId(Long userId);
    List<FoodRequest> findByStatus(String status);
}
