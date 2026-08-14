package com.ligaccuver.itda.was.dto;

import com.ligaccuver.itda.was.domain.entity.RentalRequest;
import com.ligaccuver.itda.was.domain.enums.RentalStatus;
import lombok.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalRequestResponse {
    private Long id;
    private Long itemId;
    private ShareItemResponse item;
    private UUID requesterId;
    private MemberDto requester;
    private UUID ownerId;
    private MemberDto owner;
    private LocalDate startDate;
    private LocalDate endDate;
    private String requestMessage;
    private String rejectReason;
    private RentalStatus status;
    private String statusName;
    private OffsetDateTime handoverConfirmedAt;
    private OffsetDateTime returnedAt;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public static RentalRequestResponse fromEntity(RentalRequest entity, ShareItemResponse item, MemberDto requester, MemberDto owner) {
        if (entity == null) return null;
        return RentalRequestResponse.builder()
                .id(entity.getId())
                .itemId(entity.getItemId())
                .item(item)
                .requesterId(entity.getRequesterId())
                .requester(requester)
                .ownerId(entity.getOwnerId())
                .owner(owner)
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .requestMessage(entity.getRequestMessage())
                .rejectReason(entity.getRejectReason())
                .status(entity.getStatus())
                .statusName(entity.getStatus() != null ? entity.getStatus().getDescription() : null)
                .handoverConfirmedAt(entity.getHandoverConfirmedAt())
                .returnedAt(entity.getReturnedAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
