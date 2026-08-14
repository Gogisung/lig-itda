package com.ligaccuver.itda.was.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalRejectRequest {
    private String rejectReason;
}
