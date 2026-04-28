package com.bigdo.mapper;

import com.bigdo.domain.CollData;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CollDataMapper {

    List<CollData> selectAllCollData();
    int insertCollData(CollData collData);
    int updateCollDateById(CollData collData);
    void deleteById(long id);

    // 查询未压缩的滤波数据（限制数量）
    List<CollData> selectUncompressedFilteredDataLimited(int limit);

    // 分页查询未压缩的滤波数据
    List<CollData> selectUncompressedFilteredDataPaginated(int offset, int limit);

    // 统计未压缩的滤波数据数量
    int countUncompressedFilteredData();

    // 批量插入压缩数据
    int batchInsertCompressedData(List<CollData> compressedList);

    // 标记数据为已压缩
    int markAsCompressed(List<Long> ids);

    // 查询压缩后的数据
    List<CollData> selectCompressedData(int limit);
}