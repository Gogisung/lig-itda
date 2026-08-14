package com.ligaccuver.itda.was.dto;

import com.ligaccuver.itda.was.domain.entity.ShareItem;
import com.ligaccuver.itda.was.domain.enums.Category;
import com.ligaccuver.itda.was.domain.enums.ItemCondition;
import com.ligaccuver.itda.was.domain.enums.ItemStatus;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShareItemResponse {
    private Long id;
    private UUID ownerId;
    private MemberDto owner;
    private String title;
    private Category category;
    private String categoryName;
    private String description;
    private ItemCondition itemCondition;
    private String itemConditionName;
    private String location;
    private Integer maxRentalDays;
    private ItemStatus status;
    private String statusName;
    private String imageUrls;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public static ShareItemResponse fromEntity(ShareItem entity, MemberDto owner) {
        if (entity == null) return null;
        return ShareItemResponse.builder()
                .id(entity.getId())
                .ownerId(entity.getOwnerId())
                .owner(owner)
                .title(entity.getTitle())
                .category(entity.getCategory())
                .categoryName(entity.getCategory() != null ? entity.getCategory().getDescription() : null)
                .description(entity.getDescription())
                .itemCondition(entity.getItemCondition())
                .itemConditionName(entity.getItemCondition() != null ? entity.getItemCondition().getDescription() : null)
                .location(entity.getLocation())
                .maxRentalDays(entity.getMaxRentalDays())
                .status(entity.getStatus())
                .statusName(entity.getStatus() != null ? entity.getStatus().getDescription() : null)
                .imageUrls(entity.getImageUrls())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
