package com.processquality.mapper;
import com.processquality.dto.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
@Mapper
public interface MemberMapper {
    MemberDTO findByUserId(@Param("userId") String userId);
    int insert(MemberDTO member);
}
