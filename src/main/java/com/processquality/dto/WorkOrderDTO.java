package com.processquality.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class WorkOrderDTO {
    private Long workId;
    private String workNo;
    private Long productId;
    private Integer quantity;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private String edp;
    private String size;
    private Long defectQuantity;
    // 작업 목록에 표시할 현재 공정과 공정 상태
    private String currentDepartmentName;
    private String currentProcessStatus;
}
