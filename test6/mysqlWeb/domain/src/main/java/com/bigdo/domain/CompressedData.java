package com.bigdo.domain;

import java.io.Serializable;

/**
 * 滤波数据实体类（只存储滤波后的数据）
 */
public class CompressedData implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;                    // 主键ID
    private String ip;                  // 设备IP
    private String temp;                // 滤波后温度
    private String hum;                 // 滤波后湿度
    private String light;               // 滤波后光照
    private String rd;                  // 滤波后距离
    private String time;                // 采集时间
    private String dataType;            // 数据类型：filtered
    private Integer isCompressed;       // 是否压缩：0-否，1-是
    private Long originalId;            // 原始数据ID（如果有）
    private String status;              // 状态：normal/anomaly

    // ==================== Getters and Setters ====================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getTemp() {
        return temp;
    }

    public void setTemp(String temp) {
        this.temp = temp;
    }

    public String getHum() {
        return hum;
    }

    public void setHum(String hum) {
        this.hum = hum;
    }

    public String getLight() {
        return light;
    }

    public void setLight(String light) {
        this.light = light;
    }

    public String getRd() {
        return rd;
    }

    public void setRd(String rd) {
        this.rd = rd;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    public Integer getIsCompressed() {
        return isCompressed;
    }

    public void setIsCompressed(Integer isCompressed) {
        this.isCompressed = isCompressed;
    }

    public Long getOriginalId() {
        return originalId;
    }

    public void setOriginalId(Long originalId) {
        this.originalId = originalId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "CompressedData{" +
                "id=" + id +
                ", ip='" + ip + '\'' +
                ", temp='" + temp + '\'' +
                ", hum='" + hum + '\'' +
                ", light='" + light + '\'' +
                ", rd='" + rd + '\'' +
                ", time='" + time + '\'' +
                ", dataType='" + dataType + '\'' +
                ", isCompressed=" + isCompressed +
                ", originalId=" + originalId +
                ", status='" + status + '\'' +
                '}';
    }
}