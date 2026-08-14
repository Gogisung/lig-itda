package com.ligaccuver.itda.was.domain.enums;

public enum ItemCondition {
    NEW("새 상품급"),
    EXCELLENT("상태 양호 (기스 없음)"),
    GOOD("사용감 있음"),
    FAIR("작동 가능 (사용감 다수)");

    private final String description;

    ItemCondition(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
