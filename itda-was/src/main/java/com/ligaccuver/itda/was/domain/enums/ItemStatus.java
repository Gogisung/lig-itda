package com.ligaccuver.itda.was.domain.enums;

public enum ItemStatus {
    AVAILABLE("대여 가능"),
    RENTED("대여 중"),
    INACTIVE("숨김/비활성화");

    private final String description;

    ItemStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
