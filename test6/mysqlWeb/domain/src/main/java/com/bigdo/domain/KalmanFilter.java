package com.bigdo.domain;

/**
 * 卡尔曼滤波算法
 * 用于过滤传感器数据中的噪声和不正常数据
 *
 * 使用场景：
 * - 当传感器数据突然变化时，先不信任，逐步调整
 * - 如果持续变化，滤波值会跟随
 * - 可以有效过滤瞬时噪声
 */
public class KalmanFilter {

    private double Q;  // 过程噪声协方差（越小越信任模型，推荐0.001-0.1）
    private double R;  // 测量噪声协方差（越小越信任测量值，推荐0.1-1）
    private double P;  // 估计误差协方差
    private double K;  // 卡尔曼增益
    private double X;  // 滤波后的值

    /**
     * 构造函数
     * @param Q 过程噪声协方差（越小滤波越平滑）
     * @param R 测量噪声协方差（越小越跟随测量值）
     * @param initialValue 初始值
     */
    public KalmanFilter(double Q, double R, double initialValue) {
        this.Q = Q;        // 设置信任预测程度
        this.R = R;        // 设置信任传感器程度
        this.P = 1.0;      // 初始误差（默认不确定）
        this.X = initialValue; // 初始值（第一帧数据）
    }

    /**
     * 默认构造函数
     * Q=0.01, R=0.1, 初始值=0
     */
    public KalmanFilter() {
        this(0.01, 0.1, 0);
    }

    /**
     * 更新滤波值
     * @param measurement 当前测量值
     * @return 滤波后的值
     */
    public double update(double measurement) {//传入一个原始测量值，进行卡尔曼滤波，返回平滑后的值
        // 预测阶段
        double X_pred = X;
        double P_pred = P + Q;

        // 更新阶段
        K = P_pred / (P_pred + R);
        X = X_pred + K * (measurement - X_pred);//最终值 = 预测值 + 卡尔曼增益 × (测量值 − 预测值)
        P = (1 - K) * P_pred;//更新误差协方差

        return X;
    }

    /**
     * 批量滤波
     * @param measurements 测量值数组
     * @return 滤波后的数组
     */
    public double[] batchUpdate(double[] measurements) {
        // 1. 创建一个和原始数据一样大的结果数组
        double[] filtered = new double[measurements.length];

        // 2. 遍历每个数据
        for (int i = 0; i < measurements.length; i++) {
            // 3. 逐个滤波
            filtered[i] = update(measurements[i]);
        }

        // 4. 返回滤波后的数组
        return filtered;
    }

    /**
     * 重置滤波器
     * @param initialValue 新的初始值
     */
    public void reset(double initialValue) {
        this.P = 1.0;
        this.X = initialValue;
    }

    /**
     * 获取当前滤波值
     */
    public double getCurrentValue() {
        return X;
    }

    /**
     * 获取当前卡尔曼增益
     */
    public double getKalmanGain() {
        return K;
    }
}