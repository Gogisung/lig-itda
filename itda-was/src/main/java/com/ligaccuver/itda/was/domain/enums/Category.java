package com.ligaccuver.itda.was.domain.enums;

public enum Category {
    IT("IT/전자기기"),
    BOOK("도서"),
    APPLIANCE("생활/가전"),
    LEISURE("레저/스포츠"),
    ETC("기타");

    private final String description;

    Category(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
