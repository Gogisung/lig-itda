package com.ligaccuver.itda.was.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalCreateRequest {
    private Long itemId;
    private Long requesterId; // Optional if passed via auth or header
    private LocalDate startDate;
    private LocalDate endDate;
    private String requestMessage;
}
