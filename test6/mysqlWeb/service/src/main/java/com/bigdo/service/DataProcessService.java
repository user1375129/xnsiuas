package com.bigdo.service;

import com.bigdo.domain.KalmanFilter;
import com.bigdo.domain.CollData;
import com.bigdo.domain.CompressedData;
import com.bigdo.mapper.CollDataMapper;
import com.bigdo.mapper.CompressedDataMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingDeque;

@Service
public class DataProcessService {

    @Autowired
    private CollDataMapper collDataMapper;

    @Autowired
    private CompressedDataMapper compressedDataMapper;

    private final Map<String, DeviceNormalRange> deviceRanges = new ConcurrentHashMap<>();
    private final Map<String, Integer> anomalyCounters = new ConcurrentHashMap<>();
    private final Map<String, KalmanFilter> tempFilters = new ConcurrentHashMap<>();

    private static final int MAX_ANOMALY_COUNT = 3;

    private static class DeviceNormalRange {
        double tempLow, tempHigh;
        double humLow, humHigh;
        double lightLow, lightHigh;
        double rdLow, rdHigh;

        private final Queue<Double> tempHistory = new LinkedList<>();
        private final Queue<Double> humHistory = new LinkedList<>();
        private final Queue<Double> lightHistory = new LinkedList<>();
        private final Queue<Double> rdHistory = new LinkedList<>();
        private static final int HISTORY_SIZE = 3;

        public DeviceNormalRange() {
            this.tempLow = 20; this.tempHigh = 27;
            this.humLow = 30; this.humHigh = 100;
            this.lightLow = 0; this.lightHigh = 1200;
            this.rdLow = 0; this.rdHigh = 300;
        }

        public boolean isTempNormal(double v) { return v >= tempLow && v <= tempHigh; }
        public boolean isHumNormal(double v) { return v >= humLow && v <= humHigh; }
        public boolean isLightNormal(double v) { return v >= lightLow && v <= lightHigh; }
        public boolean isRdNormal(double v) { return v >= rdLow && v <= rdHigh; }

        public void updateRange(double temp, double hum, double light, double rd) {
            addToHistory(tempHistory, temp);
            addToHistory(humHistory, hum);
            addToHistory(lightHistory, light);
            addToHistory(rdHistory, rd);

            if (tempHistory.size() >= HISTORY_SIZE) {
                double avg = average(tempHistory);
                double std = stdDev(tempHistory, avg);
                tempLow = Math.max(10, avg - std * 2);
                tempHigh = Math.min(40, avg + std * 2);
            }
            if (humHistory.size() >= HISTORY_SIZE) {
                double avg = average(humHistory);
                double std = stdDev(humHistory, avg);
                humLow = Math.max(20, avg - std * 2);
                humHigh = Math.min(90, avg + std * 2);
            }
            if (lightHistory.size() >= HISTORY_SIZE) {
                double avg = average(lightHistory);
                double std = stdDev(lightHistory, avg);
                lightLow = Math.max(0, avg - std * 2);
                lightHigh = Math.min(1200, avg + std * 2);
            }
            if (rdHistory.size() >= HISTORY_SIZE) {
                double avg = average(rdHistory);
                double std = stdDev(rdHistory, avg);
                rdLow = Math.max(0, avg - std * 2);
                rdHigh = Math.min(500, avg + std * 2);
            }
        }

        private void addToHistory(Queue<Double> q, double v) {
            q.add(v);
            while (q.size() > HISTORY_SIZE) q.poll();
        }

        private double average(Queue<Double> q) {
            double sum = 0;
            for (double v : q) sum += v;
            return sum / q.size();
        }

        private double stdDev(Queue<Double> q, double mean) {
            double sum = 0;
            for (double v : q) sum += Math.pow(v - mean, 2);
            return Math.sqrt(sum / q.size());
        }
    }

    @PostConstruct
    public void init() {
        System.out.println("✅ 数据处理服务启动完成（仅滤波，不存储预测值）");
    }

    /**
     * 处理传感器数据 - 只进行滤波和存储，不进行LSTM预测存储
     */
    public CollData processData(String deviceIp, double rawTemp, double rawHum,
                                double rawLight, double rawRd) {

        // 安全获取设备范围
        DeviceNormalRange range = deviceRanges.get(deviceIp);
        if (range == null) {
            range = new DeviceNormalRange();
            deviceRanges.put(deviceIp, range);
        }

        boolean isAnomaly = !range.isTempNormal(rawTemp) ||
                !range.isHumNormal(rawHum) ||
                !range.isLightNormal(rawLight) ||
                !range.isRdNormal(rawRd);

        if (isAnomaly) {
            int count = anomalyCounters.getOrDefault(deviceIp, 0) + 1;
            anomalyCounters.put(deviceIp, count);
            System.out.println("⚠️ 异常数据 [设备:" + deviceIp + "] 计数=" + count);

            if (count < MAX_ANOMALY_COUNT) {
                System.out.println("   → 数据已丢弃（等待确认）");
                return null;
            }

            System.out.println("   → 连续异常，更新设备正常范围");
            range.updateRange(rawTemp, rawHum, rawLight, rawRd);
            anomalyCounters.put(deviceIp, 0);
        } else {
            anomalyCounters.put(deviceIp, 0);
        }

        // 应用卡尔曼滤波
        double filteredTemp = applyKalmanFilter(deviceIp, rawTemp);

        // 构建并存储滤波后的数据
        CollData data = buildCollData(deviceIp, filteredTemp, rawHum, rawLight, rawRd);
        collDataMapper.insertCollData(data);

        System.out.println("✅ 滤波数据已存储 [设备:" + deviceIp + "] 温度=" + filteredTemp
                + "℃, 湿度=" + rawHum + "%, 光照=" + rawLight + "lux, 雷达=" + rawRd + "cm");

        return data;
    }

    /**
     * 应用卡尔曼滤波
     */
    private double applyKalmanFilter(String deviceIp, double rawValue) {
        KalmanFilter filter = tempFilters.get(deviceIp);
        if (filter == null) {
            filter = new KalmanFilter(0.01, 0.1, rawValue);
            tempFilters.put(deviceIp, filter);
        }
        return filter.update(rawValue);
    }

    /**
     * 构建采集数据对象（只存储滤波后的数据）
     */
    private CollData buildCollData(String ip, double temp, double hum, double light, double rd) {
        CollData data = new CollData();
        data.setTemp(String.format("%.2f", temp));
        data.setHum(String.format("%.2f", hum));
        data.setLight(String.format("%.2f", light));
        data.setRd(String.format("%.2f", rd));
        data.setIp(ip);
        data.setDataType("filtered");
        data.setIsCompressed(0);
        data.setTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        data.setStatus("normal");
        return data;
    }

    /**
     * 获取设备的历史采集数据
     */
    public List<CollData> getDeviceCollHistory(String deviceIp, int limit) {
        // 可根据需要实现
        return new ArrayList<>();
    }

    /**
     * 获取统计信息
     */
    public Map<String, Object> getCompressionStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("activeDevices", tempFilters.size());
        stats.put("anomalyCounters", new HashMap<>(anomalyCounters));
        stats.put("deviceRanges", deviceRanges.size());
        return stats;
    }

    /**
     * 清除设备数据
     */
    public void clearDeviceData(String deviceIp) {
        deviceRanges.remove(deviceIp);
        anomalyCounters.remove(deviceIp);
        tempFilters.remove(deviceIp);
        System.out.println("🗑️ 清除设备数据: " + deviceIp);
    }

    /**
     * 清除所有设备数据
     */
    public void clearAllDeviceData() {
        deviceRanges.clear();
        anomalyCounters.clear();
        tempFilters.clear();
        System.out.println("🗑️ 清除所有设备数据");
    }

    @PreDestroy
    public void shutdown() {
        System.out.println("✅ 数据处理服务已关闭");
        System.out.println("📊 最终统计 - 活跃设备数: " + tempFilters.size());
    }
}