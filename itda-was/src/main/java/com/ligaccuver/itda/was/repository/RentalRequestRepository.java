package com.ligaccuver.itda.was.repository;

import com.ligaccuver.itda.was.domain.entity.RentalRequest;
import com.ligaccuver.itda.was.domain.enums.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RentalRequestRepository extends JpaRepository<RentalRequest, Long> {

    List<RentalRequest> findByRequesterIdOrderByCreatedAtDesc(UUID requesterId);

    List<RentalRequest> findByOwnerIdOrderByCreatedAtDesc(UUID ownerId);

    List<RentalRequest> findByItemIdOrderByCreatedAtDesc(Long itemId);

    List<RentalRequest> findByRequesterIdAndStatus(UUID requesterId, RentalStatus status);

    List<RentalRequest> findByOwnerIdAndStatus(UUID ownerId, RentalStatus status);
}
