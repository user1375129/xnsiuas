package com.bigdo.service.impl;

import com.bigdo.domain.CollData;
import com.bigdo.mapper.CollDataMapper;
import com.bigdo.service.CollDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @作者：  
 * @创建时间： 2022/11/28
 * @版本： 1.0
 * @描述：
 */
@Service
public class CollDataServiceImpl implements CollDataService {

    @Autowired
    CollDataMapper collDataMapper;

    @Override
    public List<CollData> selectAll() {
        return collDataMapper.selectAllCollData();
    }

    @Override
    public void inserData(CollData collData) {
        collDataMapper.insertCollData(collData);
    }
    @Override
    public int updateCollDateById(CollData collData) {
        return collDataMapper.updateCollDateById(collData);
    }

    @Override
    public void deleteCollDataById(long id) {
        collDataMapper.deleteById(id);
    }

    @Override
    public List<CollData> selectCompressedData(int limit) { return collDataMapper.selectCompressedData(limit); }

}
