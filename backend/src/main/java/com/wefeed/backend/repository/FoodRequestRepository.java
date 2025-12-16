package com.wefeed.backend.repository;

import com.wefeed.backend.model.FoodRequest;
import com.wefeed.backend.model.FoodRequest.RequestStatus;
import com.wefeed.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoodRequestRepository extends JpaRepository<FoodRequest, Long> {

    List<FoodRequest> findByEndUser(User endUser);

    List<FoodRequest> findByNgo(User ngo);

    List<FoodRequest> findByRequestStatus(RequestStatus status);

    List<FoodRequest> findByNgoAndRequestStatus(User ngo, RequestStatus status);

    List<FoodRequest> findByNgoAndRequestStatusOrderByCreatedAtDesc(User ngo, RequestStatus status);
}