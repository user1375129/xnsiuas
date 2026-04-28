package com.bigdo.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * LSTM 时序预测算法（传感器专用）
 * 使用滑动窗口 + 加权机制预测下一次采集值
 */
public class LstmPredictor {

    private static final int INPUT_STEPS = 5;      // 输入窗口大小
    private static final double LEARNING_RATE = 0.01;  // 学习率
    private static final double MOMENTUM = 0.9;        // 动量因子

    // LSTM 权重参数
    private double[] inputWeights;    // 输入权重
    private double[] hiddenWeights;    // 隐藏层权重
    private double outputWeight;

    // 动量缓存
    private double[] inputWeightDelta;
    private double[] hiddenWeightDelta;
    private double outputWeightDelta;

    // 隐藏状态（记忆）
    private double hiddenState = 0.0;
    private double cellState = 0.0;

    // 历史预测误差（用于自适应调整）
    private double lastError = 0.0;
    private double adaptiveFactor = 1.0;

    public LstmPredictor() {
        // 初始化权重
        inputWeights = new double[INPUT_STEPS];
        hiddenWeights = new double[INPUT_STEPS];
        inputWeightDelta = new double[INPUT_STEPS];
        hiddenWeightDelta = new double[INPUT_STEPS];

        // 随机初始化权重
        for (int i = 0; i < INPUT_STEPS; i++) {
            inputWeights[i] = (Math.random() - 0.5) * 0.5;
            hiddenWeights[i] = (Math.random() - 0.5) * 0.5;
        }
        outputWeight = (Math.random() - 0.5) * 0.5;
    }

    /**
     * 预测下一个值（基础方法）
     */
    public double predict(double[] values) {
        if (values == null || values.length < INPUT_STEPS) {
            return 0.0;
        }
        return lstmPredict(values);
    }

    /**
     * 预测并返回置信区间
     */
    public PredictionWithConfidence predictWithConfidence(double[] values) {
        double predicted = predict(values);
        double confidence = calculateConfidence(values);
        return new PredictionWithConfidence(predicted, confidence);
    }

    /**
     * 使用历史数据训练并预测
     */
    public double predictWithTraining(double[] values, double actualValue) {
        if (values == null || values.length < INPUT_STEPS) {
            return 0.0;
        }

        double predicted = lstmPredict(values);

        // 如果有实际值，进行在线学习
        if (!Double.isNaN(actualValue) && actualValue > 0) {
            double error = actualValue - predicted;
            train(values, actualValue);
            updateAdaptiveFactor(error);
        }

        return predicted;
    }

    /**
     * LSTM 核心预测逻辑
     * 实现门控机制：遗忘门、输入门、输出门
     */
    private double lstmPredict(double[] values) {
        int n = values.length;
        int start = Math.max(0, n - INPUT_STEPS);

        // 1. 提取输入序列
        double[] inputSeq = new double[INPUT_STEPS];
        for (int i = 0; i < INPUT_STEPS; i++) {
            inputSeq[i] = values[start + i];
        }

        // 2. 归一化输入
        double[] normalized = normalize(inputSeq);

        // 3. LSTM 门控计算
        double forgetGate = sigmoid(computeForgetGate(normalized));
        double inputGate = sigmoid(computeInputGate(normalized));
        double outputGate = sigmoid(computeOutputGate(normalized));

        // 4. 候选细胞状态
        double candidateCell = tanh(computeCandidateCell(normalized));

        // 5. 更新细胞状态和隐藏状态
        cellState = forgetGate * cellState + inputGate * candidateCell;
        hiddenState = outputGate * tanh(cellState);

        // 6. 输出预测（加入自适应因子）
        double rawOutput = outputWeight * hiddenState;

        // 7. 趋势增强（检测序列趋势）
        double trend = detectTrend(inputSeq);

        // 8. 最终预测
        double prediction = rawOutput + trend * 0.3;

        // 9. 反归一化
        prediction = denormalize(prediction, inputSeq);

        // 10. 添加微小随机扰动（模拟真实环境）
        prediction = prediction + (Math.random() - 0.5) * prediction * 0.01 * adaptiveFactor;

        prediction = Math.max(0, Math.min(100, prediction)); // 限制在合理范围内
        return Math.round(prediction * 100) / 100.0; // 保留两位小数
    }

    /**
     * 计算遗忘门
     */
    private double computeForgetGate(double[] input) {
        double sum = 0;
        for (int i = 0; i < INPUT_STEPS; i++) {
            sum += inputWeights[i] * input[i] + hiddenWeights[i] * hiddenState;
        }
        return sum;
    }

    /**
     * 计算输入门
     */
    private double computeInputGate(double[] input) {
        double sum = 0;
        for (int i = 0; i < INPUT_STEPS; i++) {
            sum += inputWeights[i] * input[i] + hiddenWeights[i] * hiddenState;
        }
        return sum + 0.5;
    }

    /**
     * 计算输出门
     */
    private double computeOutputGate(double[] input) {
        double sum = 0;
        for (int i = 0; i < INPUT_STEPS; i++) {
            sum += inputWeights[i] * input[i] + hiddenWeights[i] * hiddenState;
        }
        return sum;
    }

    /**
     * 计算候选细胞状态
     */
    private double computeCandidateCell(double[] input) {
        double sum = 0;
        for (int i = 0; i < INPUT_STEPS; i++) {
            sum += inputWeights[i] * input[i];
        }
        return sum;
    }

    /**
     * 检测序列趋势（上升/下降）
     */
    private double detectTrend(double[] values) {
        if (values.length < 2) return 0;

        double trend = 0;
        for (int i = 1; i < values.length; i++) {
            trend += (values[i] - values[i-1]);
        }
        trend = trend / (values.length - 1);

        // 使用 tanh 限制趋势影响范围
        return Math.tanh(trend);
    }

     /**
     * 训练模型（在线学习）- 添加权重裁剪
     */
    public void train(double[] values, double target) {
        if (values == null || values.length < INPUT_STEPS) return;

        int start = Math.max(0, values.length - INPUT_STEPS);
        double[] inputSeq = new double[INPUT_STEPS];
        for (int i = 0; i < INPUT_STEPS; i++) {
            inputSeq[i] = values[start + i];
        }

        double[] normalized = normalize(inputSeq);

        // 前向传播
        double forgetGate = sigmoid(computeForgetGate(normalized));
        double inputGate = sigmoid(computeInputGate(normalized));
        double outputGate = sigmoid(computeOutputGate(normalized));
        double candidateCell = tanh(computeCandidateCell(normalized));

        cellState = forgetGate * cellState + inputGate * candidateCell;
        hiddenState = outputGate * tanh(cellState);
        double prediction = outputWeight * hiddenState;

        // 计算误差
        double error = target - prediction;
        lastError = error;

        // 反向传播
        double outputGradient = error * LEARNING_RATE;

        // 限制梯度大小，防止爆炸
        outputGradient = Math.max(-1, Math.min(1, outputGradient));

        // 更新输出权重
        double newOutputDelta = MOMENTUM * outputWeightDelta + outputGradient * hiddenState;
        outputWeight += newOutputDelta;
        outputWeightDelta = newOutputDelta;

        // 限制输出权重范围
        outputWeight = Math.max(-5, Math.min(5, outputWeight));

        // 更新输入权重
        double hiddenGradient = outputGradient * outputWeight * tanhDerivative(hiddenState);
        hiddenGradient = Math.max(-1, Math.min(1, hiddenGradient));

        for (int i = 0; i < INPUT_STEPS; i++) {
            double newInputDelta = MOMENTUM * inputWeightDelta[i] +
                    LEARNING_RATE * hiddenGradient * normalized[i];
            inputWeights[i] += newInputDelta;
            inputWeightDelta[i] = newInputDelta;

            // 权重裁剪，防止爆炸（更严格的限制）
            inputWeights[i] = Math.max(-0.5, Math.min(0.5, inputWeights[i]));
        }
    }

    /**
     * 更新自适应因子
     */
    private void updateAdaptiveFactor(double error) {
        // 根据误差波动调整扰动大小
        if (Math.abs(error) > 0.1) {
            adaptiveFactor = Math.min(2.0, adaptiveFactor * 1.1);
        } else if (Math.abs(error) < 0.01) {
            adaptiveFactor = Math.max(0.5, adaptiveFactor * 0.9);
        }
    }

    /**
     * 计算预测置信度
     */
    private double calculateConfidence(double[] values) {
        if (values.length < 2) return 0.5;

        // 基于数据稳定性计算置信度
        double variance = calculateVariance(values);
        double stability = 1.0 / (1.0 + variance * 10);

        // 基于历史误差
        double errorConfidence = 1.0 / (1.0 + Math.abs(lastError) * 5);

        return (stability + errorConfidence) / 2;
    }

    /**
     * 计算方差
     */
    private double calculateVariance(double[] values) {
        double mean = 0;
        for (double v : values) mean += v;
        mean /= values.length;

        double variance = 0;
        for (double v : values) {
            variance += Math.pow(v - mean, 2);
        }
        return variance / values.length;
    }

    /**
     * 归一化
     */
    private double[] normalize(double[] values) {
        double min = Double.MAX_VALUE;
        double max = Double.MIN_VALUE;

        for (double v : values) {
            min = Math.min(min, v);
            max = Math.max(max, v);
        }

        double range = max - min;
        if (range < 0.0001) range = 1;

        double[] normalized = new double[values.length];
        for (int i = 0; i < values.length; i++) {
            normalized[i] = (values[i] - min) / range;
        }
        return normalized;
    }

    /**
     * 反归一化 - 添加数值范围限制
     */
    private double denormalize(double normalized, double[] original) {
        double min = Double.MAX_VALUE;
        double max = Double.MIN_VALUE;

        for (double v : original) {
            min = Math.min(min, v);
            max = Math.max(max, v);
        }

        double range = max - min;
        if (range < 0.0001) range = 1;

        double result = normalized * range + min;

        // 添加数值范围限制，防止爆炸
        // 温度范围：0-50度，湿度：0-100%，光照：0-1200，雷达：0-200
        result = Math.max(0, Math.min(100, result));

        // 保留两位小数
        return Math.round(result * 100) / 100.0;
    }

    /**
     * Sigmoid 激活函数
     */
    private double sigmoid(double x) {
        return 1.0 / (1.0 + Math.exp(-x));
    }

    /**
     * Tanh 激活函数
     */
    private double tanh(double x) {
        return Math.tanh(x);
    }

    /**
     * Tanh 导数
     */
    private double tanhDerivative(double x) {
        double tanhX = Math.tanh(x);
        return 1 - tanhX * tanhX;
    }

    /**
     * 重置状态（切换设备时调用）
     */
    public void resetState() {
        hiddenState = 0.0;
        cellState = 0.0;
        lastError = 0.0;
        adaptiveFactor = 1.0;
    }

    /**
     * 批量预测（用于多步预测）
     */
    public double[] predictNextN(double[] history, int n) {
        if (history == null || history.length < INPUT_STEPS) {
            return new double[n];
        }

        double[] predictions = new double[n];
        double[] currentWindow = new double[INPUT_STEPS];

        // 复制最后 INPUT_STEPS 个值
        System.arraycopy(history, history.length - INPUT_STEPS, currentWindow, 0, INPUT_STEPS);

        for (int step = 0; step < n; step++) {
            double pred = lstmPredict(currentWindow);
            predictions[step] = pred;

            // 滑动窗口
            for (int i = 0; i < INPUT_STEPS - 1; i++) {
                currentWindow[i] = currentWindow[i + 1];
            }
            currentWindow[INPUT_STEPS - 1] = pred;
        }

        return predictions;
    }

    // ==================== 内部类 ====================

    public static class PredictionWithConfidence {
        public double predictedValue;
        public double confidence;

        public PredictionWithConfidence(double predictedValue, double confidence) {
            this.predictedValue = predictedValue;
            this.confidence = confidence;
        }
    }

    public static class DataPoint {
        public double value;
        public String time;
        public int index;

        public DataPoint(double value, String time, int index) {
            this.value = value;
            this.time = time;
            this.index = index;
        }
    }

    public static class PredictionResult {
        public List<DataPoint> historyData;
        public double predictValue;
        public double confidence;
        public int originalCount;

        public PredictionResult() {
            historyData = new ArrayList<>();
            confidence = 0.5;
        }
    }

    public static PredictionResult predict(double[] values, String[] times) {
        PredictionResult result = new PredictionResult();
        if (values == null || values.length == 0) {
            return result;
        }

        LstmPredictor predictor = new LstmPredictor();
        result.predictValue = predictor.predict(values);

        for (int i = 0; i < values.length && i < times.length; i++) {
            result.historyData.add(new DataPoint(values[i], times[i], i));
        }
        result.originalCount = values.length;

        return result;
    }

    public static <T> PredictionResult predictList(List<T> dataList,
                                                   java.util.function.ToDoubleFunction<T> extractor) {
        PredictionResult result = new PredictionResult();
        if (dataList == null || dataList.isEmpty()) {
            return result;
        }

        double[] values = dataList.stream().mapToDouble(extractor).toArray();
        LstmPredictor predictor = new LstmPredictor();
        result.predictValue = predictor.predict(values);
        result.originalCount = values.length;

        return result;
    }
}