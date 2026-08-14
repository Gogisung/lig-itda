package com.ligaccuver.itda.was.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalCreateRequest {
    private Long itemId;
    private UUID requesterId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String requestMessage;
}
