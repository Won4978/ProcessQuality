package com.processquality.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class WorkProcessDTO {
    private Long processId;
    private Long workId;
    private Integer departmentId;
    private Integer inputQuantity;
    private Integer outputQuantity;
    private String status;
    private String workerName; // 작업 시작 시 확정한 공정 담당자
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String departmentName;
    private Long defectQuantity;
    // 관리자 현황판에 표시할 제품 및 작업 정보
    private String workNo;
    private String edp;
    private String size;
}
