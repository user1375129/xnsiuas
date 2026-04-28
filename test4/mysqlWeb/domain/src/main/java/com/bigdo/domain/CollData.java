package com.bigdo.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

/**
 * @作者：  
 * @创建时间： 2022/11/28
 * @版本： 1.0
 * @描述： 数据实体类 id+温度+湿度
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CollData {

    // id
    long id;

    // 温度
    String temp;

    // 湿度
    String hum;

    // 光照
    String light;

    //酒精
    String alcohol;

    String co2;
    String tvoc;
    //String tvocStatus; // TVOC状态

    // 超声波距离
    String distance;

    // noise
    String noise;

    // people
    String people;

    //
    String dev;
    String water;
    String stu;
    String time;
    String status;
    String ip;

}
