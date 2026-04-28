package com.bigdo.service;

import com.bigdo.domain.CollData;

import java.util.List;

/**
 * @作者：  
 * @创建时间： 2022/11/28
 * @版本： 1.0
 * @描述：
 */
public interface CollDataService {

    public List<CollData> selectAll();

    public void inserData(CollData collData);

    public int updateCollDateById(CollData collData);

    public void deleteCollDataById(long id);

    public List<CollData> selectCompressedData(int limit);
}
