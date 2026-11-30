package com.processquality.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface WorkSequenceMapper {
    Integer lockNumber(@Param("size") String size);
    int updateNumber(@Param("size") String size, @Param("number") int number);
}
