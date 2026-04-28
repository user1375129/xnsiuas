package com.bigdo.Utils;

import com.bigdo.domain.CollData;
import java.util.*;

/**
 * K-means聚类算法工具类
 * @作者：wyx
 * @创建时间： 2025/10/17
 * @版本： 1.0
 * @描述： K-means聚类算法实现 - 使用温度、湿度、酒精、CO2、TVOC数据，可从中选择三个维度
 */
public class KMeansUtil {

    /**
     * 数据点类
     */
    public static class DataPoint {
        public double temp;    // 温度
        public double hum;     // 湿度
        public double alcohol; // 酒精
        public double co2;     // CO2
        public double tvoc;    // TVOC
        public int cluster;    // 聚类结果

        public DataPoint(double temp, double hum, double alcohol, double co2, double tvoc) {
            this.temp = temp;
            this.hum = hum;
            this.alcohol = alcohol;
            this.co2 = co2;
            this.tvoc = tvoc;
            this.cluster = -1; // 初始化为未分类
        }

        /**
         * 计算到另一个数据点的距离
         */
        public double distanceTo(DataPoint other) {
            return Math.sqrt(
                    Math.pow(this.temp - other.temp, 2) +
                            Math.pow(this.hum - other.hum, 2) +
                            Math.pow(this.alcohol - other.alcohol, 2) +
                            Math.pow(this.co2 - other.co2, 2) +
                            Math.pow(this.tvoc - other.tvoc, 2)
            );
        }

        @Override
        public String toString() {
            return String.format("温度:%.2f, 湿度:%.2f, 酒精:%.2f, CO2:%.2f, TVOC:%.2f, 聚类:%d",
                    temp, hum, alcohol, co2, tvoc, cluster);
        }
    }

    /**
     * 数据标准化
     * 公式：(x - min) / (max - min)
     */
    public static List<DataPoint> normalizeDataPoints(List<DataPoint> dataPoints) {
        if (dataPoints == null || dataPoints.isEmpty()) {
            return dataPoints;
        }

        // 计算每个维度的最小值和最大值
        double minTemp = dataPoints.stream().mapToDouble(p -> p.temp).min().orElse(0);
        double maxTemp = dataPoints.stream().mapToDouble(p -> p.temp).max().orElse(1);
        double minHum = dataPoints.stream().mapToDouble(p -> p.hum).min().orElse(0);
        double maxHum = dataPoints.stream().mapToDouble(p -> p.hum).max().orElse(1);
        double minAlcohol = dataPoints.stream().mapToDouble(p -> p.alcohol).min().orElse(0);
        double maxAlcohol = dataPoints.stream().mapToDouble(p -> p.alcohol).max().orElse(1);
        double minCo2 = dataPoints.stream().mapToDouble(p -> p.co2).min().orElse(0);
        double maxCo2 = dataPoints.stream().mapToDouble(p -> p.co2).max().orElse(1);
        double minTvoc = dataPoints.stream().mapToDouble(p -> p.tvoc).min().orElse(0);
        double maxTvoc = dataPoints.stream().mapToDouble(p -> p.tvoc).max().orElse(1);

        // 避免除零
        if (maxTemp - minTemp == 0) maxTemp = minTemp + 1;
        if (maxHum - minHum == 0) maxHum = minHum + 1;
        if (maxAlcohol - minAlcohol == 0) maxAlcohol = minAlcohol + 1;
        if (maxCo2 - minCo2 == 0) maxCo2 = minCo2 + 1;
        if (maxTvoc - minTvoc == 0) maxTvoc = minTvoc + 1;

        List<DataPoint> normalizedPoints = new ArrayList<>();
        for (DataPoint point : dataPoints) {
            DataPoint normalized = new DataPoint(
                    (point.temp - minTemp) / (maxTemp - minTemp),
                    (point.hum - minHum) / (maxHum - minHum),
                    (point.alcohol - minAlcohol) / (maxAlcohol - minAlcohol),
                    (point.co2 - minCo2) / (maxCo2 - minCo2),
                    (point.tvoc - minTvoc) / (maxTvoc - minTvoc)
            );
            normalizedPoints.add(normalized);
        }

        return normalizedPoints;
    }

    /**
     * K-means++初始质心选择
     */
    private static List<DataPoint> kmeansPlusPlusInit(List<DataPoint> dataPoints, int k) {
        List<DataPoint> centroids = new ArrayList<>();
        Random random = new Random();

        // 1. 随机选择第一个质心
        int firstIndex = random.nextInt(dataPoints.size());
        centroids.add(copyDataPoint(dataPoints.get(firstIndex)));

        // 2. 选择后续质心，后续质心选择距离现有质心较远的点（概率与距离平方成正比）
        for (int i = 1; i < k; i++) {
            double[] distances = new double[dataPoints.size()];
            double totalDistance = 0;

            // 计算每个点到最近质心的距离
            for (int j = 0; j < dataPoints.size(); j++) {
                DataPoint point = dataPoints.get(j);
                double minDistance = Double.MAX_VALUE;

                for (DataPoint centroid : centroids) {
                    double distance = point.distanceTo(centroid);
                    if (distance < minDistance) {
                        minDistance = distance;
                    }
                }

                distances[j] = minDistance * minDistance; // 使用距离的平方
                totalDistance += distances[j];
            }

            // 根据距离概率选择下一个质心
            double randomValue = random.nextDouble() * totalDistance;
            double cumulative = 0;
            for (int j = 0; j < dataPoints.size(); j++) {
                cumulative += distances[j];
                if (cumulative >= randomValue) {
                    centroids.add(copyDataPoint(dataPoints.get(j)));
                    break;
                }
            }
        }

        return centroids;
    }

    private static DataPoint copyDataPoint(DataPoint original) {
        return new DataPoint(original.temp, original.hum, original.alcohol, original.co2, original.tvoc);
    }

    /**
     * 执行K-means聚类
     * @param dataPoints 数据点列表
     * @param k 聚类数量
     * @param maxIterations 最大迭代次数
     * @return 聚类结果
     */
    public static List<DataPoint> kmeans(List<DataPoint> dataPoints, int k, int maxIterations) {
        if (dataPoints == null || dataPoints.isEmpty() || k <= 0 || k > dataPoints.size()) {
            return dataPoints;
        }

        // 数据标准化
        List<DataPoint> normalizedPoints = normalizeDataPoints(dataPoints);
        List<DataPoint> originalPoints = new ArrayList<>(dataPoints); // 保存原始数据

        // 使用K-means++改进初始质心选择
        List<DataPoint> centroids = kmeansPlusPlusInit(normalizedPoints, k);

//        System.out.println("初始质心选择完成，共 " + k + " 个质心");

        boolean changed;
        int iteration = 0;
        double prevTotalDistance = Double.MAX_VALUE;

        do {
            changed = false;
            double totalDistance = 0;

            // 分配每个点到最近的质心
            for (DataPoint point : normalizedPoints) {
                int nearestCluster = findNearestCluster(point, centroids);
                totalDistance += point.distanceTo(centroids.get(nearestCluster));

                if (point.cluster != nearestCluster) {
                    point.cluster = nearestCluster;
                    changed = true;
                }
            }

            // 重新计算质心
            List<DataPoint> newCentroids = calculateCentroids(normalizedPoints, k);
            centroids = newCentroids;

            iteration++;

            // 提前终止：如果距离变化很小
            if (Math.abs(prevTotalDistance - totalDistance) < 0.001) {
                System.out.println("提前终止：距离变化小于阈值");
                break;
            }
            prevTotalDistance = totalDistance;

        } while (changed && iteration < maxIterations);

        // 将聚类结果映射回原始数据
        for (int i = 0; i < originalPoints.size(); i++) {
            originalPoints.get(i).cluster = normalizedPoints.get(i).cluster;
        }

//        System.out.println("K-means聚类完成，共迭代 " + iteration + " 次");
        return originalPoints;
    }

    /**
     * 找到最近的质心
     */
    private static int findNearestCluster(DataPoint point, List<DataPoint> centroids) {
        int nearestCluster = 0;
        double minDistance = Double.MAX_VALUE;

        for (int i = 0; i < centroids.size(); i++) {
            double distance = point.distanceTo(centroids.get(i));
            if (distance < minDistance) {
                minDistance = distance;
                nearestCluster = i;
            }
        }

        return nearestCluster;
    }

    /**
     * 计算新的质心
     */
    private static List<DataPoint> calculateCentroids(List<DataPoint> dataPoints, int k) {
        List<DataPoint> centroids = new ArrayList<>();
        Map<Integer, List<DataPoint>> clusters = new HashMap<>();

        // 按聚类分组
        for (DataPoint point : dataPoints) {
            clusters.computeIfAbsent(point.cluster, key -> new ArrayList<>()).add(point);
        }

        // 计算每个聚类的质心
        for (int i = 0; i < k; i++) {
            List<DataPoint> clusterPoints = clusters.get(i);
            if (clusterPoints == null || clusterPoints.isEmpty()) {
                // 如果聚类为空，使用随机点
                DataPoint randomPoint = dataPoints.get(new Random().nextInt(dataPoints.size()));
                centroids.add(copyDataPoint(randomPoint));
                continue;
            }

            double sumTemp = 0, sumHum = 0, sumAlcohol = 0, sumCo2 = 0, sumTvoc = 0;
            for (DataPoint point : clusterPoints) {
                sumTemp += point.temp;
                sumHum += point.hum;
                sumAlcohol += point.alcohol;
                sumCo2 += point.co2;
                sumTvoc += point.tvoc;
            }

            int count = clusterPoints.size();
            DataPoint centroid = new DataPoint(
                    sumTemp / count,
                    sumHum / count,
                    sumAlcohol / count,
                    sumCo2 / count,
                    sumTvoc / count
            );
            centroids.add(centroid);
        }

        return centroids;
    }

    /**
     * 将CollData转换为DataPoint
     */
    public static DataPoint convertToDataPoint(CollData collData) {
        try {
            double temp = Double.parseDouble(collData.getTemp());
            double hum = Double.parseDouble(collData.getHum());
            double alcohol = Double.parseDouble(collData.getAlcohol());
            double co2 = Double.parseDouble(collData.getCo2());
            double tvoc = Double.parseDouble(collData.getTvoc());

            return new DataPoint(temp, hum, alcohol, co2, tvoc);
        } catch (NumberFormatException e) {
            System.out.println("数据转换失败: " + e.getMessage() + " - 数据: " + collData);
            return null;
        } catch (Exception e) {
            System.out.println("数据转换异常: " + e.getMessage() + " - 数据: " + collData);
            return null;
        }
    }

    /**
     * 获取聚类统计信息
     * k：指定的聚类数量
     */
    public static Map<String, Object> getClusterStats(List<DataPoint> dataPoints, int k) {
        Map<String, Object> stats = new HashMap<>();
        Map<Integer, List<DataPoint>> clusters = new HashMap<>();

        for (DataPoint point : dataPoints) {
            clusters.computeIfAbsent(point.cluster, key -> new ArrayList<>()).add(point);
        }

        List<Map<String, Object>> clusterInfo = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            List<DataPoint> clusterPoints = clusters.get(i);
            if (clusterPoints != null && !clusterPoints.isEmpty()) {
                Map<String, Object> info = new HashMap<>();
                info.put("cluster", i);
                info.put("count", clusterPoints.size());

                // 计算各维度平均值
                info.put("avgTemp", clusterPoints.stream().mapToDouble(p -> p.temp).average().orElse(0));
                info.put("avgHum", clusterPoints.stream().mapToDouble(p -> p.hum).average().orElse(0));
                info.put("avgAlcohol", clusterPoints.stream().mapToDouble(p -> p.alcohol).average().orElse(0));
                info.put("avgCo2", clusterPoints.stream().mapToDouble(p -> p.co2).average().orElse(0));
                info.put("avgTvoc", clusterPoints.stream().mapToDouble(p -> p.tvoc).average().orElse(0));

                // 计算各维度标准差
                info.put("stdTemp", calculateStd(clusterPoints, p -> p.temp));
                info.put("stdHum", calculateStd(clusterPoints, p -> p.hum));
                info.put("stdAlcohol", calculateStd(clusterPoints, p -> p.alcohol));
                info.put("stdCo2", calculateStd(clusterPoints, p -> p.co2));
                info.put("stdTvoc", calculateStd(clusterPoints, p -> p.tvoc));

                clusterInfo.add(info);
            }
        }

        stats.put("clusters", clusterInfo);
        stats.put("totalPoints", dataPoints.size());
        stats.put("actualClusters", clusterInfo.size());
        return stats;
    }

    /**
     * 计算标准差
     */
    private static double calculateStd(List<DataPoint> points, java.util.function.ToDoubleFunction<DataPoint> mapper) {
        double mean = points.stream().mapToDouble(mapper).average().orElse(0);
        double variance = points.stream()
                .mapToDouble(mapper)
                .map(x -> Math.pow(x - mean, 2))
                .average()
                .orElse(0);
        return Math.sqrt(variance);
    }
}