package com.bigdo.controller;

import com.bigdo.Utils.SensorClassificationUtil;
import com.bigdo.domain.CollData;
import com.bigdo.domain.CompressedData;
import com.bigdo.domain.LstmPredictor;
import com.bigdo.mapper.CompressedDataMapper;
import com.bigdo.service.impl.CollDataServiceImpl;
import com.bigdo.Utils.KMeansUtil;
import com.bigdo.service.DataProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Controller
public class CollDataContoller {

    @Autowired
    CollDataServiceImpl collDataService;

    @Autowired
    DataProcessService dataProcessService;

    @Autowired
    CompressedDataMapper compressedDataMapper;

    // 缓存每个设备的LSTM预测器
    private final Map<String, LstmPredictor> tempPredictorCache = new ConcurrentHashMap<>();
    private final Map<String, LstmPredictor> humPredictorCache = new ConcurrentHashMap<>();
    private final Map<String, LstmPredictor> lightPredictorCache = new ConcurrentHashMap<>();
    private final Map<String, LstmPredictor> rdPredictorCache = new ConcurrentHashMap<>();

    // 缓存每个数据点的历史预测值（固定不变）
    private final Map<Long, Map<String, Double>> historyPredictCache = new ConcurrentHashMap<>();

    // 缓存预测器的训练状态（是否已训练）
    private volatile boolean isTrained = false;
    private List<Double> cachedTempHistory = new ArrayList<>();
    private List<Double> cachedHumHistory = new ArrayList<>();
    private List<Double> cachedLightHistory = new ArrayList<>();
    private List<Double> cachedRdHistory = new ArrayList<>();

    @GetMapping("/index")
    private String index() {
        return "index";
    }

    @GetMapping("/chart")
    private String chart() {
        return "chart";
    }

    @ResponseBody
    @GetMapping("/selectAll")
    public List<CollData> selectAllCollData() {
        return collDataService.selectAll();
    }

    /**
     * 获取带预测值的数据（历史预测值缓存，不会变化）
     */
    @ResponseBody
    @GetMapping("/getChartData")
    public Map<String, Object> getChartData(@RequestParam(defaultValue = "30") int historyCount,
                                            @RequestParam(defaultValue = "3") int futureSteps) {
        Map<String, Object> result = new HashMap<>();

        List<CollData> collDataList = collDataService.selectAll();
        if (collDataList == null || collDataList.isEmpty()) {
            result.put("success", false);
            result.put("message", "暂无数据");
            return result;
        }

        // 按时间正序排序
        List<CollData> sortedByTimeAsc = collDataList.stream()
                .sorted(Comparator.comparing(CollData::getTime, Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.toList());

        // 取最近的数据
        int startIndex = Math.max(0, sortedByTimeAsc.size() - historyCount);
        List<CollData> recentData = sortedByTimeAsc.subList(startIndex, sortedByTimeAsc.size());

        // 时间标签
        List<String> timeLabels = new ArrayList<>();
        for (CollData data : recentData) {
            String timeStr = data.getTime();
            if (timeStr != null && timeStr.length() >= 16) {
                timeLabels.add(timeStr.substring(11, 16));
            } else {
                timeLabels.add(timeStr != null ? timeStr : "");
            }
        }

        // 提取所有有效数据（过滤掉异常值，只使用滤波后的数据）
        List<CollData> validData = sortedByTimeAsc.stream()
                .filter(d -> d.getDataType() == null || "filtered".equals(d.getDataType()))
                .collect(Collectors.toList());

        List<Double> allTemps = new ArrayList<>();
        List<Double> allHums = new ArrayList<>();
        List<Double> allLights = new ArrayList<>();
        List<Double> allRds = new ArrayList<>();
        List<Long> allIds = new ArrayList<>();

        for (CollData data : validData) {
            allTemps.add(parseDouble(data.getTemp()));
            allHums.add(parseDouble(data.getHum()));
            allLights.add(parseDouble(data.getLight()));
            allRds.add(parseDouble(data.getRd()));
            allIds.add(data.getId());
        }

        // 如果数据量变化，重新训练LSTM（只训练一次，基于所有历史数据）
        if (!isTrained || allTemps.size() != cachedTempHistory.size()) {
            trainAllPredictors(allTemps, allHums, allLights, allRds, allIds);
            cachedTempHistory = new ArrayList<>(allTemps);
            cachedHumHistory = new ArrayList<>(allHums);
            cachedLightHistory = new ArrayList<>(allLights);
            cachedRdHistory = new ArrayList<>(allRds);
            isTrained = true;
        }

        // 获取最近数据的实际值
        List<Double> tempActual = new ArrayList<>();
        List<Double> humActual = new ArrayList<>();
        List<Double> lightActual = new ArrayList<>();
        List<Double> rdActual = new ArrayList<>();

        // 获取历史预测值（从缓存中读取）
        List<Double> tempHistoryPredict = new ArrayList<>();
        List<Double> humHistoryPredict = new ArrayList<>();
        List<Double> lightHistoryPredict = new ArrayList<>();
        List<Double> rdHistoryPredict = new ArrayList<>();

        for (CollData data : recentData) {
            tempActual.add(parseDouble(data.getTemp()));
            humActual.add(parseDouble(data.getHum()));
            lightActual.add(parseDouble(data.getLight()));
            rdActual.add(parseDouble(data.getRd()));

            Map<String, Double> pred = historyPredictCache.get(data.getId());
            if (pred != null) {
                tempHistoryPredict.add(pred.getOrDefault("temp", parseDouble(data.getTemp())));
                humHistoryPredict.add(pred.getOrDefault("hum", parseDouble(data.getHum())));
                lightHistoryPredict.add(pred.getOrDefault("light", parseDouble(data.getLight())));
                rdHistoryPredict.add(pred.getOrDefault("rd", parseDouble(data.getRd())));
            } else {
                tempHistoryPredict.add(parseDouble(data.getTemp()));
                humHistoryPredict.add(parseDouble(data.getHum()));
                lightHistoryPredict.add(parseDouble(data.getLight()));
                rdHistoryPredict.add(parseDouble(data.getRd()));
            }
        }

        // 预测未来N个点（使用训练好的预测器）
        LstmPredictor tempPredictor = tempPredictorCache.get("global_temp");
        LstmPredictor humPredictor = humPredictorCache.get("global_hum");
        LstmPredictor lightPredictor = lightPredictorCache.get("global_light");
        LstmPredictor rdPredictor = rdPredictorCache.get("global_rd");

        double[] tempHistoryArray = allTemps.stream().mapToDouble(Double::doubleValue).toArray();
        double[] humHistoryArray = allHums.stream().mapToDouble(Double::doubleValue).toArray();
        double[] lightHistoryArray = allLights.stream().mapToDouble(Double::doubleValue).toArray();
        double[] rdHistoryArray = allRds.stream().mapToDouble(Double::doubleValue).toArray();

        double[] tempFuture = tempPredictor.predictNextN(tempHistoryArray, futureSteps);
        double[] humFuture = humPredictor.predictNextN(humHistoryArray, futureSteps);
        double[] lightFuture = lightPredictor.predictNextN(lightHistoryArray, futureSteps);
        double[] rdFuture = rdPredictor.predictNextN(rdHistoryArray, futureSteps);

        List<Double> tempFutureList = new ArrayList<>();
        List<Double> humFutureList = new ArrayList<>();
        List<Double> lightFutureList = new ArrayList<>();
        List<Double> rdFutureList = new ArrayList<>();

        for (int i = 0; i < futureSteps; i++) {
            tempFutureList.add(clamp(tempFuture[i], 0, 45));
            humFutureList.add(clamp(humFuture[i], 0, 100));
            lightFutureList.add(clamp(lightFuture[i], 0, 1300));
            rdFutureList.add(clamp(rdFuture[i], 0, 200));
        }

        // 未来标签
        List<String> futureLabels = new ArrayList<>();
        for (int i = 1; i <= futureSteps; i++) {
            futureLabels.add("+" + i);
        }

        // 置信度
        double confidence = tempPredictor.predictWithConfidence(tempHistoryArray).confidence;

        result.put("success", true);
        result.put("timeLabels", timeLabels);
        result.put("futureLabels", futureLabels);
        result.put("tempActual", tempActual);
        result.put("humActual", humActual);
        result.put("lightActual", lightActual);
        result.put("rdActual", rdActual);
        result.put("tempHistoryPredict", tempHistoryPredict);
        result.put("humHistoryPredict", humHistoryPredict);
        result.put("lightHistoryPredict", lightHistoryPredict);
        result.put("rdHistoryPredict", rdHistoryPredict);
        result.put("tempFuture", tempFutureList);
        result.put("humFuture", humFutureList);
        result.put("lightFuture", lightFutureList);
        result.put("rdFuture", rdFutureList);
        result.put("confidence", Math.round(confidence * 100) / 100.0);

        return result;
    }

    /**
     * 训练所有预测器并缓存历史预测值
     */
    private void trainAllPredictors(List<Double> temps, List<Double> hums,
                                    List<Double> lights, List<Double> rds,
                                    List<Long> ids) {
        if (temps.size() < 6) return;

        // 创建新的预测器
        LstmPredictor tempPredictor = new LstmPredictor();
        LstmPredictor humPredictor = new LstmPredictor();
        LstmPredictor lightPredictor = new LstmPredictor();
        LstmPredictor rdPredictor = new LstmPredictor();

        // 清空历史预测缓存
        historyPredictCache.clear();

        // 逐步训练并记录每个点的预测值
        for (int i = 5; i < temps.size(); i++) {
            double[] tempPrev = new double[5];
            double[] humPrev = new double[5];
            double[] lightPrev = new double[5];
            double[] rdPrev = new double[5];

            for (int j = 0; j < 5; j++) {
                tempPrev[j] = temps.get(i - 5 + j);
                humPrev[j] = hums.get(i - 5 + j);
                lightPrev[j] = lights.get(i - 5 + j);
                rdPrev[j] = rds.get(i - 5 + j);
            }

            // 预测当前点（基于之前的数据）
            double tempPred = tempPredictor.predict(tempPrev);
            double humPred = humPredictor.predict(humPrev);
            double lightPred = lightPredictor.predict(lightPrev);
            double rdPred = rdPredictor.predict(rdPrev);

            // 缓存预测值
            Map<String, Double> predMap = new HashMap<>();
            predMap.put("temp", clamp(tempPred, 0, 45));
            predMap.put("hum", clamp(humPred, 0, 100));
            predMap.put("light", clamp(lightPred, 0, 1300));
            predMap.put("rd", clamp(rdPred, 0, 200));
            historyPredictCache.put(ids.get(i), predMap);

            // 用实际值训练
            tempPredictor.predictWithTraining(tempPrev, temps.get(i));
            humPredictor.predictWithTraining(humPrev, hums.get(i));
            lightPredictor.predictWithTraining(lightPrev, lights.get(i));
            rdPredictor.predictWithTraining(rdPrev, rds.get(i));
        }

        // 对于前5个点，用实际值作为预测值
        for (int i = 0; i < Math.min(5, ids.size()); i++) {
            Map<String, Double> predMap = new HashMap<>();
            predMap.put("temp", temps.get(i));
            predMap.put("hum", hums.get(i));
            predMap.put("light", lights.get(i));
            predMap.put("rd", rds.get(i));
            historyPredictCache.put(ids.get(i), predMap);
        }

        // 缓存训练好的预测器
        tempPredictorCache.put("global_temp", tempPredictor);
        humPredictorCache.put("global_hum", humPredictor);
        lightPredictorCache.put("global_light", lightPredictor);
        rdPredictorCache.put("global_rd", rdPredictor);

        System.out.println("✅ LSTM预测器训练完成，共训练 " + temps.size() + " 条数据，缓存 " + historyPredictCache.size() + " 个预测值");
    }

    /**
     * 重置LSTM预测器（当需要重新训练时调用）
     */
    @ResponseBody
    @GetMapping("/resetPredictor")
    public Map<String, Object> resetPredictor() {
        tempPredictorCache.clear();
        humPredictorCache.clear();
        lightPredictorCache.clear();
        rdPredictorCache.clear();
        historyPredictCache.clear();
        isTrained = false;
        cachedTempHistory.clear();
        cachedHumHistory.clear();
        cachedLightHistory.clear();
        cachedRdHistory.clear();

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "LSTM预测器已重置，下次请求将重新训练");
        return result;
    }

    private double parseDouble(String value) {
        if (value == null || value.isEmpty()) return 0;
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double clamp(double value, double min, double max) {
        if (Double.isNaN(value)) return min;
        return Math.max(min, Math.min(max, value));
    }

    // ==================== 原有接口 ====================

    @ResponseBody
    @PostMapping("/updateCollDateById")
    public int updateCollDateById(@RequestBody CollData collData) {
        return collDataService.updateCollDateById(collData);
    }

    @ResponseBody
    @PostMapping("/insertCollData")
    public void insertCollData(@RequestBody CollData collData) {
        collDataService.inserData(collData);
    }

    @ResponseBody
    @GetMapping("/deleteCollDataById")
    public void deleteCollDataById(long id) {
        collDataService.deleteCollDataById(id);
    }

    @ResponseBody
    @GetMapping("/kmeansCluster")
    public Map<String, Object> kmeansCluster(@RequestParam(defaultValue = "3") int k,
                                             @RequestParam(defaultValue = "30") int count) {
        Map<String, Object> result = new HashMap<>();
        return result;
    }

    @ResponseBody
    @PostMapping("/sensorClassifySingle")
    public Map<String, Object> sensorClassifySingle(@RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();
        return result;
    }
}