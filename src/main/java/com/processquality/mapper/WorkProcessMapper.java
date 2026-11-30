package com.processquality.mapper;
import com.processquality.dto.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
@Mapper
public interface WorkProcessMapper {
    List<DepartmentDTO> departments();
    List<WorkProcessDTO> findActiveProcesses();
    List<WorkProcessDTO> findByWorkId(@Param("id") Long id);
    WorkProcessDTO active(@Param("id") Long id);
    int insert(WorkProcessDTO process);
    int start(@Param("id") Long id, @Param("workerName") String workerName);
    int complete(@Param("id") Long id,@Param("quantity") int quantity);
    int deleteByWorkId(@Param("id") Long id);
}
