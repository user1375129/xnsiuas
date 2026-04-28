package com.bigdo.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

/**
 * 旋转门压缩算法（Swing Door Trending, SDT）
 *
 * 核心原理：
 * 1. 以最后一个存储点为门轴，上下门轴 = 存储点值 ± ΔE
 * 2. 对于每个新点，计算到上下门轴的斜率
 * 3. 上斜率只保留最大值，下斜率只保留最小值
 * 4. 当下斜率 ≤ 上斜率时，门交叉，保存上一个实际点作为新门轴
 *
 * 特点：
 * - 有损压缩，通过ΔE控制精度
 * - 自动保留趋势拐点
 * - 压缩率通常可达80%-95%
 *
 * @author Bigdo
 */
public class SwingDoorCompression {

    /**
     * 数据点类
     */
    public static class DataPoint {
        public double value;      // 数值
        public String time;       // 时间字符串
        public long timestamp;    // 时间戳（毫秒）
        public int index;         // 原始索引

        public DataPoint(double value, String time, int index) {
            this.value = value;
            this.time = time;
            this.index = index;
            this.timestamp = 0;
        }

        public DataPoint(double value, long timestamp, int index) {
            this.value = value;
            this.timestamp = timestamp;
            this.index = index;
            this.time = null;
        }

        @Override
        public String toString() {
            return "DataPoint{" +
                    "value=" + value +
                    ", time='" + time + '\'' +
                    ", timestamp=" + timestamp +
                    ", index=" + index +
                    '}';
        }
    }

    /**
     * 压缩结果类
     */
    public static class CompressionResult {
        public List<DataPoint> compressedData;  // 压缩后的数据点
        public int originalCount;               // 原始数据数量
        public int compressedCount;             // 压缩后数量
        public double compressionRatio;         // 压缩率(保留点数/原始点数*100)

        public CompressionResult() {
            compressedData = new ArrayList<>();
        }

        public CompressionResult(List<DataPoint> compressed, int originalCount) {
            this.compressedData = compressed;
            this.originalCount = originalCount;
            this.compressedCount = compressed.size();
            this.compressionRatio = originalCount == 0 ? 0 :
                    (double) compressed.size() / originalCount * 100;
        }

        @Override
        public String toString() {
            return "CompressionResult{" +
                    "originalCount=" + originalCount +
                    ", compressedCount=" + compressedCount +
                    ", compressionRatio=" + String.format("%.2f", compressionRatio) + "%" +
                    '}';
        }
    }

    /**
     * 旋转门压缩器（状态机）
     */
    private static class SDTCompressor {
        private final double deltaE;           // 压缩精度（允许的误差范围）
        private final long maxIntervalMs;      // 最大时间间隔（毫秒），超时强制存储

        // 状态变量
        private double lastStoredValue;        // 上一个存储点的值
        private long lastStoredTime;           // 上一个存储点的时间戳
        private double lastRealValue;           // 上一个实际数据点的值
        private long lastRealTime;              // 上一个实际数据点的时间戳

        private boolean initialized = false;
        private boolean doorClosed = true;
        private double upperSlope = Double.NEGATIVE_INFINITY;   // 上斜率（只增大）
        private double lowerSlope = Double.POSITIVE_INFINITY;   // 下斜率（只减小）
        private double upperPivot;   // 上门轴（存储点 + ΔE）
        private double lowerPivot;   // 下门轴（存储点 - ΔE）

        /**
         * @param deltaE         压缩精度，即允许的误差范围
         * @param maxIntervalSec 最大存储间隔（秒），0表示不限制
         */
        public SDTCompressor(double deltaE, long maxIntervalSec) {
            this.deltaE = deltaE;
            this.maxIntervalMs = maxIntervalSec > 0 ? maxIntervalSec * 1000 : Long.MAX_VALUE;
        }

        /**
         * 处理一个新数据点
         * @param value   当前数据值
         * @param timeMs  当前时间戳（毫秒）
         * @return true 表示需要保存上一个实际点
         */
        public boolean process(double value, long timeMs) {
            // 精度为0时保存所有点
            if (deltaE <= 0) {
                return true;
            }

            // 第一个点：初始化并保存
            if (!initialized) {
                initialized = true;
                lastStoredValue = value;
                lastStoredTime = timeMs;
                lastRealValue = value;
                lastRealTime = timeMs;
                upperPivot = value + deltaE;
                lowerPivot = value - deltaE;
                return true;  // 保存第一个点
            }

            // 计算时间差（防止除零）
            long deltaT = timeMs - lastStoredTime;
            if (deltaT <= 0) {
                deltaT = 1;
            }

            // 如果门是关闭的，这是开门后的第一个点
            if (doorClosed) {
                upperSlope = (double) (value - upperPivot) / deltaT;
                lowerSlope = (double) (value - lowerPivot) / deltaT;
                doorClosed = false;
                lastRealValue = value;
                lastRealTime = timeMs;
                return false;  // 不保存，继续观察
            }

            // 门已经打开，计算当前点到上下门轴的斜率
            double currentUpperSlope = (double) (value - upperPivot) / deltaT;
            double currentLowerSlope = (double) (value - lowerPivot) / deltaT;

            // 更新最大上斜率和最小下斜率（单向变化）
            if (currentUpperSlope > upperSlope) {
                upperSlope = currentUpperSlope;
            }
            if (currentLowerSlope < lowerSlope) {
                lowerSlope = currentLowerSlope;
            }

            // 关键判断：当下斜率 <= 上斜率时，门交叉，需要保存前一个点
            boolean needSave = lowerSlope <= upperSlope;

            // 检查最大间隔限制
            long intervalSinceLastStored = timeMs - lastStoredTime;
            if (intervalSinceLastStored >= maxIntervalMs) {
                needSave = true;
            }

            // 更新上一个实际点
            if (needSave) {
                // 保存的是上一个实际点（lastRealValue），不是当前点
                // 保存后，以该点为新门轴重新开始
                lastStoredValue = lastRealValue;
                lastStoredTime = lastRealTime;
                upperPivot = lastStoredValue + deltaE;
                lowerPivot = lastStoredValue - deltaE;

                // 重置门状态
                doorClosed = true;
                upperSlope = Double.NEGATIVE_INFINITY;
                lowerSlope = Double.POSITIVE_INFINITY;

                // 当前点将在下一次调用时作为开门点处理
                lastRealValue = value;
                lastRealTime = timeMs;
                return true;
            } else {
                // 不保存，仅更新最后一个实际点
                lastRealValue = value;
                lastRealTime = timeMs;
                return false;
            }
        }

        /**
         * 强制结束压缩，返回是否需要保存最后一个点
         */
        public boolean finish() {
            return initialized && lastRealValue != lastStoredValue;
        }

        /**
         * 获取最后一个实际点值（用于finish时）
         */
        public double getLastRealValue() {
            return lastRealValue;
        }

        /**
         * 获取最后一个实际点时间
         */
        public long getLastRealTime() {
            return lastRealTime;
        }

        /**
         * 获取最后一个实际点索引（外部需要维护）
         */
        public int getLastRealIndex() {
            return -1; // 由外部维护
        }
    }

    /**
     * 标准旋转门压缩（使用时间戳）
     *
     * @param values       原始数值数组
     * @param timestamps   原始时间戳数组（毫秒）
     * @param deltaE       压缩精度（允许的误差范围）
     * @param maxIntervalSec 最大存储间隔（秒），0表示不限制
     * @return 压缩结果
     */
    public static CompressionResult compress(double[] values, long[] timestamps,
                                             double deltaE, long maxIntervalSec) {
        if (values == null || values.length == 0) {
            return new CompressionResult(new ArrayList<>(), 0);
        }

        SDTCompressor compressor = new SDTCompressor(deltaE, maxIntervalSec);
        List<DataPoint> compressed = new ArrayList<>();

        // 记录上一个保存点的索引
        int lastSavedIndex = -1;
        double lastSavedValue = 0;
        long lastSavedTime = 0;

        for (int i = 0; i < values.length; i++) {
            long timeMs = (timestamps != null && i < timestamps.length) ? timestamps[i] : i * 1000L;
            boolean shouldSavePrev = compressor.process(values[i], timeMs);

            if (shouldSavePrev && lastSavedIndex >= 0) {
                // 保存上一个实际点
                compressed.add(new DataPoint(lastSavedValue, lastSavedTime, lastSavedIndex));
            }

            // 更新上一个点的信息（用于下次保存）
            lastSavedValue = values[i];
            lastSavedTime = timeMs;
            lastSavedIndex = i;
        }

        // 处理最后一个点
        if (compressor.finish() && values.length > 0) {
            int lastIdx = values.length - 1;
            compressed.add(new DataPoint(values[lastIdx],
                    timestamps != null ? timestamps[lastIdx] : lastIdx * 1000L, lastIdx));
        }

        return new CompressionResult(compressed, values.length);
    }

    /**
     * 使用索引作为时间的简化版本（适用于等间隔数据）
     *
     * @param values  数值数组
     * @param deltaE  压缩精度
     * @return 压缩结果
     */
    public static CompressionResult compress(double[] values, double deltaE) {
        // 使用索引作为时间戳（假设间隔1秒）
        long[] timestamps = new long[values.length];
        for (int i = 0; i < values.length; i++) {
            timestamps[i] = i * 1000L;
        }
        // 最大间隔设为1小时，实际使用时可根据业务调整
        return compress(values, timestamps, deltaE, 3600);
    }

    /**
     * 兼容旧接口：使用字符串时间的版本
     *
     * @param values    数值数组
     * @param timeStrs  时间字符串数组（格式：yyyy-MM-dd HH:mm:ss）
     * @param deltaE    压缩精度
     * @return 压缩结果
     */
    public static CompressionResult compress(double[] values, String[] timeStrs, double deltaE) {
        if (values == null || values.length == 0) {
            return new CompressionResult(new ArrayList<>(), 0);
        }

        // 将时间字符串转换为时间戳
        long[] timestamps = new long[values.length];
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (int i = 0; i < values.length && timeStrs != null && i < timeStrs.length; i++) {
            try {
                timestamps[i] = sdf.parse(timeStrs[i]).getTime();
            } catch (Exception e) {
                timestamps[i] = i * 1000L;
            }
        }

        CompressionResult result = compress(values, timestamps, deltaE, 3600);

        // 将时间戳转回字符串（保持兼容）
        for (DataPoint dp : result.compressedData) {
            if (dp.time == null && dp.timestamp > 0) {
                dp.time = sdf.format(new java.util.Date(dp.timestamp));
            }
        }

        return result;
    }

    /**
     * 对列表数据进行压缩（通用方法）
     *
     * @param dataList       原始数据列表
     * @param valueExtractor 数值提取函数
     * @param deltaE         压缩精度
     * @return 压缩后的索引列表
     */
    public static <T> List<Integer> compressIndexes(List<T> dataList,
                                                    ToDoubleFunction<T> valueExtractor,
                                                    double deltaE) {
        if (dataList == null || dataList.isEmpty()) {
            return new ArrayList<>();
        }

        double[] values = new double[dataList.size()];
        for (int i = 0; i < dataList.size(); i++) {
            values[i] = valueExtractor.applyAsDouble(dataList.get(i));
        }

        CompressionResult result = compress(values, deltaE);

        List<Integer> compressedIndexes = new ArrayList<>();
        for (DataPoint dp : result.compressedData) {
            compressedIndexes.add(dp.index);
        }

        return compressedIndexes;
    }

    /**
     * 带最大间隔限制的压缩（推荐使用）
     *
     * @param values          数值数组
     * @param timestamps      时间戳数组（毫秒）
     * @param deltaE          压缩精度
     * @param maxIntervalSec  最大存储间隔（秒）
     * @return 压缩结果
     */
    public static CompressionResult compressWithMaxInterval(double[] values, long[] timestamps,
                                                            double deltaE, long maxIntervalSec) {
        return compress(values, timestamps, deltaE, maxIntervalSec);
    }
}