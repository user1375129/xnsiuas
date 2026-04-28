package com.bigdo.mapper;

import com.bigdo.domain.CollData;
// 删除 import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DataCollMapper {

    void insertDataColl(CollData data);

    void batchInsertDataColl(List<CollData> list);

    List<CollData> selectByTimeRange(String deviceIp, String startTime, String endTime);

    List<CollData> selectPaginated(String deviceIp, int offset, int limit);

    int countByDevice(String deviceIp);

    int countByTimeRange(String deviceIp, String startTime, String endTime);
}