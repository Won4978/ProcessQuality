package com.processquality.mapper;
import com.processquality.dto.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
@Mapper
public interface ProductMapper {
    List<ProductDTO> findAll();
    List<ProductDTO> searchByEdp(@Param("edp") String edp);
    ProductDTO findById(@Param("id") Long id);
    int insert(ProductDTO product);
    ProductDTO lockById(@Param("id") Long id);
    long countWorks(@Param("id") Long id);
    int update(ProductDTO product);
    int delete(@Param("id") Long id);
}
