package com.ligaccuver.itda.was.repository;

import com.ligaccuver.itda.was.domain.entity.ShareItem;
import com.ligaccuver.itda.was.domain.enums.Category;
import com.ligaccuver.itda.was.domain.enums.ItemStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ShareItemRepository extends JpaRepository<ShareItem, Long> {

    List<ShareItem> findByOwnerIdOrderByCreatedAtDesc(UUID ownerId);

    @Query("SELECT s FROM ShareItem s WHERE " +
           "(:category IS NULL OR s.category = :category) AND " +
           "(:status IS NULL OR s.status = :status) AND " +
           "(:keyword IS NULL OR LOWER(s.title) LIKE :keyword OR LOWER(s.description) LIKE :keyword) " +
           "ORDER BY s.createdAt DESC")
    List<ShareItem> searchItems(
            @Param("category") Category category,
            @Param("status") ItemStatus status,
            @Param("keyword") String keyword
    );
}
