package com.bigdo.mapper;

import com.bigdo.domain.CollData;
// 删除 import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AllDataMapper {

    void insertAllData(CollData data);

    void batchInsertAllData(List<CollData> list);

    // 移除 @Param，使用默认参数名
    List<CollData> selectUncompressedDataPaginated(int offset, int limit);

    int countUncompressedData();

    void markAsCompressed(List<Long> ids);

    List<CollData> selectRecentData(String deviceIp, int limit);

    List<CollData> selectByTimeRange(String deviceIp, String startTime, String endTime);

    int deleteExpiredData(String beforeTime);

    List<CollData> selectAll();

    int updateById(CollData data);

    int deleteById(long id);
}