/**
 * @Systemname:智慧校园管理系统
 * @Author:吴雨欣
 * @Description:
 * @Date:Created in $[TIME] $[DATE]
 * @Unitname:湖南农业大学信息学院物联网工程系
 * @Copyright:综合训练系统V1.0
 * @Rewriting:
 */
package com.bigdo.Utils;
import java.util.*;
/**
 * 传感器分类工具类 - 基于R-CNN思路的的"特征匹配"概念
 */
public class SensorClassificationUtil {

    // 传感器类型定义
    public enum SensorType {
        SHT3X_TEMP("SHT3X温度"),      // SHT3X温度数据
        SHT3X_HUM("SHT3X湿度"),       // SHT3X湿度数据
        MQ3_ALCOHOL("MQ3酒精"),       // MQ3酒精数据
        SGP30_CO2("SGP30 CO2"),       // SGP30 CO2数据
        SGP30_TVOC("SGP30 TVOC");     // SGP30 TVOC数据

        private final String description;

        SensorType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // 传感器数据特征模板（基于实际传感器特性范围）
    private static final Map<SensorType, SensorTemplate> SENSOR_TEMPLATES = new HashMap<>();

    static {
        initTemplates();
    }

    private static void initTemplates() {
        // SHT3X温度传感器特征 - 室内温度范围
        SENSOR_TEMPLATES.put(SensorType.SHT3X_TEMP, new SensorTemplate(
                SensorType.SHT3X_TEMP,
                20.0, 35.0,    // 典型室内温度范围
                0.5,           // 温度波动较小
                25.0           // 典型室温
        ));

        // SHT3X湿度传感器特征 - 室内湿度范围
        SENSOR_TEMPLATES.put(SensorType.SHT3X_HUM, new SensorTemplate(
                SensorType.SHT3X_HUM,
                60.0, 80.0,    // 典型室内湿度范围
                2.0,           // 湿度波动适中
                65.0           // 典型湿度
        ));

        // MQ3酒精传感器特征 - 酒精浓度范围
        SENSOR_TEMPLATES.put(SensorType.MQ3_ALCOHOL, new SensorTemplate(
                SensorType.MQ3_ALCOHOL,
                0.0, 10.0,      // 酒精浓度范围（%）
                0.1,           // 波动较小
                5.4            // 低
        ));

        // SGP30 CO2传感器特征 - CO2浓度范围
        SENSOR_TEMPLATES.put(SensorType.SGP30_CO2, new SensorTemplate(
                SensorType.SGP30_CO2,
                400.0, 1000.0, // 室内CO2典型范围
                50.0,          // 波动适中
                800.0          // 典型室内CO2
        ));

        // SGP30 TVOC传感器特征 - TVOC浓度范围
        SENSOR_TEMPLATES.put(SensorType.SGP30_TVOC, new SensorTemplate(
                SensorType.SGP30_TVOC,
                0.0, 500.0,    // TVOC典型范围
                150.0,          // 波动适中
                0.0           // 典型TVOC值
        ));
    }

    /**
     * 传感器分类结果
     */
    public static class ClassificationResult {
        private SensorType sensorType;
        private double similarity;
        private Map<SensorType, Double> allSimilarities;

        public ClassificationResult(SensorType sensorType, double similarity,
                                    Map<SensorType, Double> allSimilarities) {
            this.sensorType = sensorType;
            this.similarity = similarity;
            this.allSimilarities = allSimilarities;
        }

        // getters
        public SensorType getSensorType() { return sensorType; }
        public double getSimilarity() { return similarity; }
        public Map<SensorType, Double> getAllSimilarities() { return allSimilarities; }
    }

    /**
     * 传感器模板类
     */
    private static class SensorTemplate {
        private SensorType type;
        private double minRange;     // 最小值范围
        private double maxRange;     // 最大值范围
        private double typicalStd;   // 典型标准差
        private double typicalValue; // 典型值

        public SensorTemplate(SensorType type, double minRange, double maxRange,
                              double typicalStd, double typicalValue) {
            this.type = type;
            this.minRange = minRange;
            this.maxRange = maxRange;
            this.typicalStd = typicalStd;
            this.typicalValue = typicalValue;
        }
    }

    /**
     * 对输入的数据序列进行传感器分类
     * @param dataArray 10个数值的数组
     * @return 分类结果
     */
    public static ClassificationResult classifySensorData(double[] dataArray) {
        if (dataArray == null || dataArray.length != 10) {
            throw new IllegalArgumentException("需要 exactly 10 个数据点");
        }

        // 计算数据特征
        DataFeatures features = extractFeatures(dataArray);

        // 计算与每个传感器模板的相似度
        Map<SensorType, Double> similarities = new HashMap<>();
        for (SensorType sensorType : SensorType.values()) {
            double similarity = calculateSimilarity(features, SENSOR_TEMPLATES.get(sensorType));
            similarities.put(sensorType, similarity);
        }

        // 找到最相似的传感器类型
        SensorType bestMatch = Collections.max(similarities.entrySet(),
                Map.Entry.comparingByValue()).getKey();
        double bestSimilarity = similarities.get(bestMatch);

        return new ClassificationResult(bestMatch, bestSimilarity, similarities);
    }

    /**
     * 从字符串输入创建数据数组
     */
    public static double[] createDataFromInput(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("输入不能为空");
        }

        String[] values = input.split(",");
        if (values.length != 10) {
            throw new IllegalArgumentException("需要输入10个数值，以逗号分隔");
        }

        double[] dataArray = new double[10];
        try {
            for (int i = 0; i < 10; i++) {
                dataArray[i] = Double.parseDouble(values[i].trim());
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("数据格式错误，请确保输入的是数值且以逗号分隔");
        }

        return dataArray;
    }

    /**
     * 数据特征类
     */
    private static class DataFeatures {
        double mean;          // 平均值
        double std;           // 标准差
        double min;           // 最小值
        double max;           // 最大值
        double range;         // 范围
        double variance;      // 方差

        public DataFeatures(double[] data) {
            this.mean = calculateMean(data);
            this.std = calculateStd(data, mean);
            this.min = Arrays.stream(data).min().orElse(0);
            this.max = Arrays.stream(data).max().orElse(0);
            this.range = max - min;
            this.variance = std * std;
        }
    }

    /**
     * 提取数据特征
     */
    private static DataFeatures extractFeatures(double[] data) {
        return new DataFeatures(data);
    }

    /**
     * 计算数据序列与传感器模板的相似度（基于R-CNN的特征匹配思路）
     */
    private static double calculateSimilarity(DataFeatures features, SensorTemplate template) {
        double similarity = 0.0;

        // 1. 范围匹配度 (40%权重)
        double rangeSimilarity = calculateRangeSimilarity(features.mean, template.minRange, template.maxRange);

        // 2. 值分布匹配度 (30%权重)
        double valueSimilarity = calculateValueSimilarity(features.mean, template.typicalValue, template.maxRange - template.minRange);

        // 3. 波动特征匹配度 (30%权重)
        double stdSimilarity = calculateStdSimilarity(features.std, template.typicalStd);

        similarity = 0.4 * rangeSimilarity + 0.3 * valueSimilarity + 0.3 * stdSimilarity;

        return Math.max(0, Math.min(1, similarity)); // 限制在0-1之间
    }

    /**
     * 计算范围匹配度
     */
    private static double calculateRangeSimilarity(double mean, double minRange, double maxRange) {
        if (mean >= minRange && mean <= maxRange) {
            // 在典型范围内，计算接近程度
            double rangeCenter = (minRange + maxRange) / 2;
            double rangeWidth = maxRange - minRange;
            double distance = Math.abs(mean - rangeCenter);
            return 1.0 - (distance / (rangeWidth / 2));
        } else {
            // 超出范围，相似度较低
            return 0.1;
        }
    }

    /**
     * 计算数值相似度
     */
    private static double calculateValueSimilarity(double mean, double typicalValue, double rangeWidth) {
        double distance = Math.abs(mean - typicalValue);
        return 1.0 - (distance / rangeWidth);
    }

    /**
     * 计算标准差相似度
     */
    private static double calculateStdSimilarity(double actualStd, double typicalStd) {
        if (typicalStd == 0) return 1.0; // 避免除零
        double ratio = actualStd / typicalStd;
        return 1.0 / (1.0 + Math.abs(ratio - 1.0)); // 越接近1越相似
    }

    /**
     * 计算平均值
     */
    private static double calculateMean(double[] data) {
        return Arrays.stream(data).average().orElse(0);
    }

    /**
     * 计算标准差
     */
    private static double calculateStd(double[] data, double mean) {
        double variance = Arrays.stream(data)
                .map(x -> Math.pow(x - mean, 2))
                .average()
                .orElse(0);
        return Math.sqrt(variance);
    }

    /**
     * 验证输入数据的格式
     */
    public static boolean validateInput(String input) {
        if (input == null || input.trim().isEmpty()) {
            return false;
        }

        String[] values = input.split(",");
        if (values.length != 10) {
            return false;
        }

        // 验证每个值都是有效的数字
        for (String value : values) {
            try {
                Double.parseDouble(value.trim());
            } catch (NumberFormatException e) {
                return false;
            }
        }

        return true;
    }
}