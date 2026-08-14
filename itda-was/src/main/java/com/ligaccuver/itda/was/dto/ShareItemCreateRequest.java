package com.ligaccuver.itda.was.dto;

import com.ligaccuver.itda.was.domain.enums.Category;
import com.ligaccuver.itda.was.domain.enums.ItemCondition;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShareItemCreateRequest {
    private String title;
    private Category category;
    private String description;
    private ItemCondition itemCondition;
    private String location;
    private Integer maxRentalDays;
    private String imageUrls;
    private Long ownerId; // Optional if passed via auth or query param
}
