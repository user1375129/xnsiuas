package com.bigdo.service.impl;

import com.bigdo.domain.CollData;
import com.bigdo.mapper.AllDataMapper;
import com.bigdo.mapper.DataCollMapper;
import com.bigdo.service.CollDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CollDataServiceImpl implements CollDataService {

    @Autowired
    private AllDataMapper allDataMapper;

    @Autowired
    private DataCollMapper dataCollMapper;

    /**
     * 查询所有数据（从 alldata 表）
     * 方法名必须与接口一致：selectAll()
     */
    @Override
    public List<CollData> selectAll() {  // 改为 selectAll()
        return allDataMapper.selectRecentData(null, 10000);
    }

    /**
     * 插入数据（到 alldata 表）
     * 方法名必须与接口一致：inserData()（注意接口中是 inserData，不是 insertData）
     */
    @Override
    public void inserData(CollData data) {  // 改为 inserData()
        if (data != null) {
            allDataMapper.insertAllData(data);
        }
    }

    /**
     * 更新数据
     */
    @Override
    public int updateCollDateById(CollData data) {
        if (data == null || data.getId() == 0) {  // long类型不能用null比较，用0判断
            return 0;
        }
        // 需要先实现 AllDataMapper 中的 updateById 方法
        // return allDataMapper.updateById(data);
        return 0;
    }

    /**
     * 根据ID删除数据
     * 返回类型必须与接口一致：void
     */
    @Override
    public void deleteCollDataById(long id) {  // 改为 void，删除 int 返回值
        // 调用 Mapper 的删除方法
        allDataMapper.deleteById(id);
    }

    /**
     * 查询压缩数据（从 datacoll 表）
     */
    @Override
    public List<CollData> selectCompressedData(int limit) {
        return dataCollMapper.selectPaginated(null, 0, limit);
    }
}