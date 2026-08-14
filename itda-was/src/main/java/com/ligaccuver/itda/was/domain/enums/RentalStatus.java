package com.ligaccuver.itda.was.domain.enums;

public enum RentalStatus {
    PENDING("승인 대기"),
    APPROVED("승인 완료 (수령 대기)"),
    REJECTED("대여 거절"),
    IN_USE("사용 중"),
    RETURN_PENDING("반납 신청"),
    RETURNED("반납 완료"),
    CANCELLED("신청 취소");

    private final String description;

    RentalStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
