package com.processquality.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StatisticsDTO {
    private String departmentName;
    private String groupName;
    private Long inputQuantity = 0L;
    private Long outputQuantity = 0L;
    private Long quantity = 0L;
}
