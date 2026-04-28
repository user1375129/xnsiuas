package com.bigdo.mapper;

import com.bigdo.domain.CompressedData;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface CompressedDataMapper {

    /**
     * 根据原始ID查询滤波数据
     */
    CompressedData selectByOriginalId(@Param("originalId") Long originalId);

    /**
     * 根据原始ID列表批量查询滤波数据
     */
    List<CompressedData> selectByOriginalIds(@Param("originalIds") List<Long> originalIds);
}