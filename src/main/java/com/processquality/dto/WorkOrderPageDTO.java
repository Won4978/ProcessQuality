package com.processquality.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

// 작업 목록의 검색 결과와 페이지 정보를 함께 전달한다.
@Getter
@AllArgsConstructor
public class WorkOrderPageDTO {
    private final List<WorkOrderDTO> works;
    private final int totalCount;
    private final int currentPage;
    private final int totalPages;
    private final int offset;
}
