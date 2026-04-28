package com.bigdo.service;

import com.bigdo.domain.KalmanFilter;
import com.bigdo.domain.SwingDoorCompression;
import com.bigdo.domain.CollData;
import com.bigdo.mapper.AllDataMapper;
import com.bigdo.mapper.DataCollMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class DataProcessService {

    @Autowired
    private AllDataMapper allDataMapper;      // alldata 表

    @Autowired
    private DataCollMapper dataCollMapper;    // datacoll 表

    // 每个设备的正常值范围
    private Map<String, DeviceNormalRange> deviceRanges = new ConcurrentHashMap<>();

    // 每个设备的突变计数器
    private Map<String, Integer> anomalyCounters = new ConcurrentHashMap<>();

    // 卡尔曼滤波器（可选）
    private Map<String, KalmanFilter> tempFilters = new ConcurrentHashMap<>();

    private static final double COMPRESS_THRESHOLD = 0.01;

    // 异常检测参数
    private static final int MAX_ANOMALY_COUNT = 3;

    // 独立线程池
    private ExecutorService compressExecutor;
    private ScheduledExecutorService scheduler;
    private AtomicBoolean isCompressing = new AtomicBoolean(false);
    private AtomicBoolean isDiscardingDuringCompress = new AtomicBoolean(false);

    /**
     * 设备正常值范围（内部类）
     */
    private static class DeviceNormalRange {
        double tempLow, tempHigh;
        double humLow, humHigh;
        double lightLow, lightHigh;
        double rdLow, rdHigh;

        private Queue<Double> tempHistory = new LinkedList<>();
        private Queue<Double> humHistory = new LinkedList<>();
        private Queue<Double> lightHistory = new LinkedList<>();
        private Queue<Double> rdHistory = new LinkedList<>();
        private static final int HISTORY_SIZE = 3;

        public DeviceNormalRange() {
            this.tempLow = 20; this.tempHigh = 27;
            this.humLow = 20; this.humHigh = 100;
            this.lightLow = 0; this.lightHigh = 1200;
            this.rdLow = 0; this.rdHigh = 120;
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

            if (tempHistory.size() >= 3) {
                double avg = average(tempHistory);
                double std = stdDev(tempHistory, avg);
                tempLow = avg - std * 2;
                tempHigh = avg + std * 2;
                tempLow = Math.max(10, Math.min(tempLow, 30));
                tempHigh = Math.min(40, Math.max(tempHigh, 25));
            }

            if (humHistory.size() >= 3) {
                double avg = average(humHistory);
                double std = stdDev(humHistory, avg);
                humLow = avg - std * 2;
                humHigh = avg + std * 2;
                humLow = Math.max(20, Math.min(humLow, 50));
                humHigh = Math.min(90, Math.max(humHigh, 70));
            }

            if (lightHistory.size() >= 3) {
                double avg = average(lightHistory);
                double std = stdDev(lightHistory, avg);
                lightLow = avg - std * 2;
                lightHigh = avg + std * 2;
                lightLow = Math.max(0, lightLow);
                lightHigh = Math.min(1200, lightHigh);
            }

            if (rdHistory.size() >= 3) {
                double avg = average(rdHistory);
                double std = stdDev(rdHistory, avg);
                rdLow = avg - std * 2;
                rdHigh = avg + std * 2;
                rdLow = Math.max(0, rdLow);
                rdHigh = Math.min(500, rdHigh);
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
    public void startScheduledCompress() {
        compressExecutor = Executors.newFixedThreadPool(2, r -> {
            Thread t = new Thread(r, "CompressWorker");
            t.setDaemon(true);
            return t;
        });

        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "CompressScheduler");
            t.setDaemon(true);
            return t;
        });

        scheduler.scheduleAtFixedRate(() -> {
            if (isCompressing.get()) return;
            // 修复1: 方法名改为 countUncompressedData()
            int count = allDataMapper.countUncompressedData();
            if (count < 3) return;
            compressExecutor.submit(this::executeCompressTask);
        }, 60, 120, TimeUnit.SECONDS);

        System.out.println("✅ 压缩任务调度器已启动");
    }

    /**
     * 卡尔曼滤波方法
     */
    private double applyKalmanFilter(Map<String, KalmanFilter> filters, String key, double value) {
        KalmanFilter filter = filters.get(key);
        if (filter == null) {
            filter = new KalmanFilter(0.01, 0.1, value);
            filters.put(key, filter);
        }
        return filter.update(value);
    }

    /**
     * 处理数据：异常检测 + 卡尔曼滤波 + 存储
     */
    public CollData processData(String deviceIp, double rawTemp, double rawHum,
                                double rawLight, double rawRd) {

        if (isDiscardingDuringCompress.get()) {
            System.out.println("🗑️ 压缩进行中，数据已丢弃 [设备:" + deviceIp + "]");
            return null;
        }

        DeviceNormalRange range = deviceRanges.computeIfAbsent(deviceIp, k -> new DeviceNormalRange());

        boolean isAnomaly = !range.isTempNormal(rawTemp) ||
                !range.isHumNormal(rawHum) ||
                !range.isLightNormal(rawLight) ||
                !range.isRdNormal(rawRd);

        if (isAnomaly) {
            int count = anomalyCounters.getOrDefault(deviceIp, 0) + 1;
            anomalyCounters.put(deviceIp, count);

            System.out.println("⚠️ 异常数据 [设备:" + deviceIp + "] 温度=" + rawTemp +
                    "℃ 湿度=" + rawHum + "% 计数=" + count + "/" + MAX_ANOMALY_COUNT);

            if (count < MAX_ANOMALY_COUNT) {
                System.out.println("   → 数据已丢弃（等待确认）");
                return null;
            } else {
                System.out.println("   → 连续" + count + "次异常，确认为真实环境变化");
                range.updateRange(rawTemp, rawHum, rawLight, rawRd);
                anomalyCounters.put(deviceIp, 0);
            }
        } else {
            if (anomalyCounters.containsKey(deviceIp)) {
                anomalyCounters.put(deviceIp, 0);
            }
        }

        double filteredTemp = applyKalmanFilter(tempFilters, deviceIp, rawTemp);

        CollData data = new CollData();
        data.setTemp(String.format("%.2f", filteredTemp));
        data.setHum(String.format("%.2f", rawHum));
        data.setLight(String.format("%.2f", rawLight));
        data.setRd(String.format("%.2f", rawRd));
        data.setIp(deviceIp);
        data.setDataType("filtered");
        data.setIsCompressed(0);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        data.setTime(sdf.format(new Date()));
        data.setStatus("normal");

        allDataMapper.insertAllData(data);

        System.out.println("✅ 存储成功 [设备:" + deviceIp + "] 温度=" + filteredTemp +
                "℃ 湿度=" + rawHum + "% 光照=" + rawLight + "lux");

        return data;
    }

    /**
     * 压缩任务
     */
    private void executeCompressTask() {
        if (!isCompressing.compareAndSet(false, true)) return;

        isDiscardingDuringCompress.set(true);

        try {
            long startTime = System.currentTimeMillis();
            System.out.println("\n🔒========== 旋转门压缩开始 ==========");

            // 修复1: 方法名改为 countUncompressedData()
            int totalCount = allDataMapper.countUncompressedData();
            System.out.println("📊 待压缩数据总量: " + totalCount + " 条");

            if (totalCount < 3) {
                System.out.println("数据不足，跳过压缩");
                return;
            }

            int batchSize = 200;
            int offset = 0;
            int totalCompressed = 0;
            int totalProcessed = 0;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            // 修复3: 定义 compressedList 和 compressedIds 变量
            List<CollData> compressedBatch = new ArrayList<>();
            List<Long> compressedIds = new ArrayList<>();
            int batchInsertSize = 500;

            while (true) {
                List<CollData> dataList = allDataMapper.selectUncompressedDataPaginated(offset, batchSize);
                if (dataList == null || dataList.isEmpty() || dataList.size() < 3) {
                    break;
                }

                totalProcessed += dataList.size();
                System.out.println("  处理第 " + (offset / batchSize + 1) + " 批，数据量: " + dataList.size());

                int size = dataList.size();
                double[] values = new double[size];
                long[] timestamps = new long[size];

                for (int i = 0; i < size; i++) {
                    CollData data = dataList.get(i);
                    try {
                        values[i] = Double.parseDouble(data.getTemp());
                        timestamps[i] = sdf.parse(data.getTime()).getTime();
                    } catch (Exception e) {
                        values[i] = 0;
                        timestamps[i] = i * 1000L;
                    }
                }

                SwingDoorCompression.CompressionResult result =
                        SwingDoorCompression.compressWithMaxInterval(values, timestamps,
                                COMPRESS_THRESHOLD, 300);

                for (SwingDoorCompression.DataPoint dp : result.compressedData) {
                    CollData original = dataList.get(dp.index);
                    CollData compressed = new CollData();
                    compressed.setTemp(original.getTemp());
                    compressed.setHum(original.getHum());
                    compressed.setLight(original.getLight());
                    compressed.setRd(original.getRd());
                    compressed.setIp(original.getIp());
                    compressed.setTime(original.getTime());
                    compressed.setDataType("compressed");
                    compressed.setOriginalId(original.getId());
                    compressed.setStatus("compressed");

                    compressedBatch.add(compressed);
                    compressedIds.add(original.getId());
                }

                totalCompressed += result.compressedData.size();
                System.out.println("    压缩结果: " + dataList.size() + " → " + result.compressedData.size() +
                        " (压缩率=" + String.format("%.2f", result.compressionRatio) + "%)");

                if (compressedBatch.size() >= batchInsertSize) {
                    dataCollMapper.batchInsertDataColl(compressedBatch);
                    allDataMapper.markAsCompressed(compressedIds);
                    compressedBatch.clear();
                    compressedIds.clear();
                }

                offset += batchSize;

                if (totalProcessed % 1000 == 0) {
                    Thread.sleep(5);
                }
            }

            // 最后一批
            if (!compressedBatch.isEmpty()) {
                dataCollMapper.batchInsertDataColl(compressedBatch);
                allDataMapper.markAsCompressed(compressedIds);
            }

            long endTime = System.currentTimeMillis();
            System.out.println("========== 压缩结束 ==========");
            System.out.println("📊 共处理 " + totalProcessed + " 条原始数据，生成 " + totalCompressed + " 条压缩数据");
            System.out.println("⏱️ 耗时: " + (endTime - startTime) + "ms");
            System.out.println("🔓 压缩完成，恢复数据接收\n");

        } catch (Exception e) {
            System.err.println("❌ 压缩任务失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            isCompressing.set(false);
            isDiscardingDuringCompress.set(false);
        }
    }

    public Map<String, Object> getCompressionStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("compressThreshold", COMPRESS_THRESHOLD);
        stats.put("activeDevices", tempFilters.size());
        stats.put("anomalyCounters", new HashMap<>(anomalyCounters));
        stats.put("isCompressing", isCompressing.get());
        stats.put("isDiscarding", isDiscardingDuringCompress.get());
        return stats;
    }

    @PreDestroy
    public void shutdown() {
        if (scheduler != null) scheduler.shutdown();
        if (compressExecutor != null) compressExecutor.shutdown();
    }
}