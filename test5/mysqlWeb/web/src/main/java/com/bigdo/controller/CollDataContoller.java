package com.bigdo.controller;

import com.bigdo.Utils.SensorClassificationUtil;
import com.bigdo.domain.CollData;
import com.bigdo.service.impl.CollDataServiceImpl;
import com.bigdo.Utils.KMeansUtil;
import com.bigdo.service.DataProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.util.List;
import java.util.*;

/**
 * @作者：  
 * @创建时间： 2022/11/29
 * @版本： 1.0
 * @描述： 数据控制controller
 */
@Controller
public class CollDataContoller {

    @Autowired
    CollDataServiceImpl collDataService;

    @Autowired
    DataProcessService dataProcessService;

    @GetMapping("/index")
    private String index(){
        return "index";
    }

    @GetMapping("/chart")
    private String chart(){
        return "chart";
    }

//    @GetMapping("/cluster")
//    private String cluster(){
//        return "cluster";
//    }
//
//    @GetMapping("/classification")
//    private String classification(){
//        return "classification";
//    }

    @ResponseBody
    @GetMapping("/selectAll")
    public List<CollData> selectAllCollData() {
        return collDataService.selectCompressedData(1000);
    }

    @ResponseBody
    @PostMapping("/updateCollDateById")
    public int updateCollDateById(@RequestBody CollData collData) {
       return collDataService.updateCollDateById(collData);
    }

    @ResponseBody
    @PostMapping("/insertCollData")
    public void insertCollData(@RequestBody CollData collData){
        collDataService.inserData(collData);
    }

//    @ResponseBody
//    @GetMapping("/export")
//    public void export(HttpServletResponse response)throws Exception{
//        List<CollData> list = collDataService.selectAllCollData();
//        ExcelWriter writer = ExcelUtil.getWriter(true);
//        writer.addHeaderAlias("id","编号");
//        writer.addHeaderAlias("supersonic","超声波");
//        writer.addHeaderAlias("temp","温度");
//        writer.addHeaderAlias("hum","湿度");
//        writer.addHeaderAlias("light","光照");
//        writer.addHeaderAlias("supersonic","超声波");
//        writer.addHeaderAlias("colltime","采集时间");
//        writer.addHeaderAlias("ip","ip");
//        writer.addHeaderAlias("address","地址");
//        writer.write(list, true);
//
//        //设置浏览器响应的格式
//        response.setContentType("application/vnd.openxmlformats-officeedocument.sheet;charset=utf-8");
//        String fileName = URLEncoder.encode("data", "UTF-8");
//        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");
//
//        ServletOutputStream out = response.getOutputStream();
//        writer.flush(out, true);
//        out.close();
//        writer.close();
//    }

    @ResponseBody
    @GetMapping("/deleteCollDataById")
    public void deleteCollDataById(long id){
        collDataService.deleteCollDataById(id);
    }



    /**
     * K-means聚类分析接口，处理请求
     */
    @ResponseBody
    @GetMapping("/kmeansCluster")
    public Map<String, Object> kmeansCluster(@RequestParam(defaultValue = "3") int k,
                                             @RequestParam(defaultValue = "30") int count) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 参数验证
            if (k < 1 || k > 10) {
                result.put("success", false);
                result.put("message", "聚类数量k应该在1-10之间");
                return result;
            }

            if (count < 1 || count > 1000) {
                result.put("success", false);
                result.put("message", "数据数量应该在1-1000之间");
                return result;
            }

//            System.out.println("开始K-means聚类分析，聚类数: " + k + ", 数据量: " + count);

            // 获取最新的数据
            List<CollData> allData = collDataService.selectAll();
            if (allData == null || allData.isEmpty()) {
                result.put("success", false);
                result.put("message", "没有可用的数据");
                return result;
            }

            // 确保不超过数据总量
            int actualCount = Math.min(count, allData.size());
            List<CollData> recentData = allData.subList(0, actualCount);

//            System.out.println("获取到 " + recentData.size() + " 条数据");

            // 转换为数据点
            List<KMeansUtil.DataPoint> dataPoints = new ArrayList<>();
            int invalidCount = 0;

            for (CollData data : recentData) {
                KMeansUtil.DataPoint point = KMeansUtil.convertToDataPoint(data);
                if (point != null) {
                    dataPoints.add(point);
                } else {
                    invalidCount++;
                }
            }

            if (invalidCount > 0) {
//                System.out.println("跳过 " + invalidCount + " 个无效数据点");
            }

//            System.out.println("成功转换 " + dataPoints.size() + " 个数据点");

            if (dataPoints.size() < k) {
                result.put("success", false);
                result.put("message", String.format("数据点数量(%d)不足，无法进行%d类聚类分析", dataPoints.size(), k));
                return result;
            }

            // 执行K-means聚类
            List<KMeansUtil.DataPoint> clusteredData = KMeansUtil.kmeans(dataPoints, k, 100);

            // 构建返回结果
            List<Map<String, Object>> clusterData = buildClusterResult(clusteredData);
            Map<String, Object> stats = KMeansUtil.getClusterStats(clusteredData, k);

            result.put("success", true);
            result.put("data", clusterData);
            result.put("stats", stats);
            result.put("message", String.format("聚类分析完成，共分析 %d 个数据点，形成 %d 个聚类",
                    dataPoints.size(), (Integer) stats.get("actualClusters")));

            System.out.println("K-means聚类分析成功");

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "聚类分析失败: " + e.getMessage());
            System.err.println("聚类分析异常: " + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    private List<Map<String, Object>> buildClusterResult(List<KMeansUtil.DataPoint> clusteredData) {
        List<Map<String, Object>> clusterData = new ArrayList<>();
        for (int i = 0; i < clusteredData.size(); i++) {
            KMeansUtil.DataPoint point = clusteredData.get(i);
            Map<String, Object> pointData = new HashMap<>();
            pointData.put("id", i);
            pointData.put("temp", point.temp);
            pointData.put("hum", point.hum);
            pointData.put("alcohol", point.alcohol);
            pointData.put("co2", point.co2);
            pointData.put("tvoc", point.tvoc);
            pointData.put("cluster", point.cluster);
            clusterData.add(pointData);
        }
        return clusterData;
    }



    /**
     * 手动输入单数据流的传感器分类接口
     */
    @ResponseBody
    @PostMapping("/sensorClassifySingle")
    public Map<String, Object> sensorClassifySingle(@RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();

        try {
            String inputData = request.get("inputData");
            if (inputData == null || inputData.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "输入数据不能为空");
                return result;
            }

            System.out.println("接收到手动输入数据: " + inputData);

            // 验证输入格式
            if (!SensorClassificationUtil.validateInput(inputData)) {
                result.put("success", false);
                result.put("message", "数据格式错误：需要10个数值，以逗号分隔");
                return result;
            }

            // 创建数据数组
            double[] dataArray = SensorClassificationUtil.createDataFromInput(inputData);

            System.out.println("开始传感器分类分析，数据: " + Arrays.toString(dataArray));

            // 执行传感器分类
            SensorClassificationUtil.ClassificationResult classificationResult =
                    SensorClassificationUtil.classifySensorData(dataArray);

            // 格式化相似度为百分比
            Map<String, Double> formattedSimilarities = new HashMap<>();
            classificationResult.getAllSimilarities().forEach((type, sim) ->
                    formattedSimilarities.put(type.name(), Math.round(sim * 10000) / 100.0));

            result.put("success", true);
            result.put("sensorType", classificationResult.getSensorType().name());
            result.put("sensorDescription", classificationResult.getSensorType().getDescription());
            result.put("similarity", Math.round(classificationResult.getSimilarity() * 10000) / 100.0);
            result.put("allSimilarities", formattedSimilarities);
            result.put("inputData", dataArray);
            result.put("message", "分类成功");

            System.out.println("传感器分类分析成功: " + classificationResult.getSensorType());

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "传感器分类失败: " + e.getMessage());
            System.err.println("传感器分类异常: " + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }
}
