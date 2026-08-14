package com.ligaccuver.itda.was.repository;

import com.ligaccuver.itda.was.domain.entity.RentalRequest;
import com.ligaccuver.itda.was.domain.enums.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RentalRequestRepository extends JpaRepository<RentalRequest, Long> {

    List<RentalRequest> findByRequesterIdOrderByCreatedAtDesc(Long requesterId);

    List<RentalRequest> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    List<RentalRequest> findByItemIdOrderByCreatedAtDesc(Long itemId);

    List<RentalRequest> findByRequesterIdAndStatus(Long requesterId, RentalStatus status);

    List<RentalRequest> findByOwnerIdAndStatus(Long ownerId, RentalStatus status);
}
