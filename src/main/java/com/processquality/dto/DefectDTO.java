package com.processquality.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class DefectDTO {
    private Long defectId;
    private Long workId;
    private Integer detectedDepartmentId;
    private Integer originDepartmentId;
    private Integer defectTypeId;
    private String workerName; // 발견 작업자
    private String originWorkerName; // 발생 작업자 (미확인 시 null)
    private Integer quantity;
    private String remark;
    private LocalDateTime createdAt;
    private String detectedDepartmentName;
    private String originDepartmentName;
    private String defectName;
}
