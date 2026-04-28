package com.bigdo.mapper;

import com.bigdo.domain.CollData;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @作者：  
 * @创建时间： 2022/11/29
 * @版本： 1.0
 * @描述：
 */
@Repository
public interface CollDataMapper {

    /**
     * @Author    
     * @Description //TODO 查询采集到的所有数据
     * @return List<CollData>
     **/
    List<CollData> selectAllCollData();

//    /**
//     * @Author    
//     * @Param
//     * @return List<CollData>
//     **/
//    int countCollData();
//
//    /**
//     * @Author    
//     * @Param
//     * @return List<CollData>
//     **/
//    int deleteCollDataById(int id);
//
    /**
     * @Author    
     * @Param
     * @return List<CollData>
     **/
    int insertCollData(CollData collData);
//
    /**
     * @Author    
     * @Param [collData]
     * @return int
     **/
    int updateCollDateById(CollData collData);

    void deleteById(long id);
}
