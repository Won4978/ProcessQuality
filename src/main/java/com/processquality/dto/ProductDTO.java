package com.processquality.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class ProductDTO {
    private Long productId;
    private String edp;
    private String size;
    private LocalDateTime createdAt;
    private Long workCount; // 해당 제품의 작업번호 수
}
