package com.ligaccuver.itda.was.dto;

import com.ligaccuver.itda.was.domain.enums.Category;
import com.ligaccuver.itda.was.domain.enums.ItemCondition;
import com.ligaccuver.itda.was.domain.enums.ItemStatus;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShareItemUpdateRequest {
    private String title;
    private Category category;
    private String description;
    private ItemCondition itemCondition;
    private String location;
    private Integer maxRentalDays;
    private ItemStatus status;
    private String imageUrls;
}
