package com.processquality.mapper;
import com.processquality.dto.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
@Mapper
public interface WorkOrderMapper {
    List<WorkOrderDTO> findAll();

    int countSearch(@Param("workNo") String workNo,
                    @Param("edp") String edp,
                    @Param("departmentId") Integer departmentId);

    List<WorkOrderDTO> findPage(@Param("workNo") String workNo,
                                @Param("edp") String edp,
                                @Param("departmentId") Integer departmentId,
                                @Param("pageSize") int pageSize,
                                @Param("offset") int offset);

    WorkOrderDTO findById(@Param("id") Long id);
    WorkOrderDTO lockById(@Param("id") Long id);
    int insert(WorkOrderDTO work);
    int complete(@Param("id") Long id);
    int deleteById(@Param("id") Long id);
}
