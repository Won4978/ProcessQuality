package com.processquality.mapper;

import com.processquality.dto.DefectDTO;
import com.processquality.dto.DefectTypeDTO;
import com.processquality.dto.StatisticsDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DefectMapper {
    List<DefectTypeDTO> types();
    List<DefectDTO> findByWorkId(@Param("id") Long id);
    int insert(DefectDTO defect);
    int deleteByWorkId(@Param("id") Long id);

    List<StatisticsDTO> processStatistics(
        @Param("size") String size,
        @Param("typeId") Integer typeId
    );

    StatisticsDTO productStatistics(
        @Param("size") String size,
        @Param("typeId") Integer typeId
    );

    List<StatisticsDTO> workerStatistics(@Param("departmentId") Integer departmentId);
}
