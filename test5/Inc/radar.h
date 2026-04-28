#ifndef RADAR_H
#define RADAR_H

#include <stdbool.h>
#include <stdint.h>

// 雷达检测结果结构体
typedef struct {
    bool motion_detected;       // 是否检测到运动 (0=无人, 1=有人)
    int distance;               // 目标距离(cm)，厘米级精度
    int signal_strength;        // 信号强度 (0-100%)
    uint16_t energy[16];        // 16个距离门的能量值（调试用）
} RadarData;

// 初始化雷达
int radar_init(void);

// 读取雷达数据
RadarData radar_read(void);

// 获取运动状态字符串
const char* radar_get_status_str(bool detected);

// 获取雷达数据字符串
void radar_get_data_string(char* buffer, int buf_size, const RadarData* data);

// 关闭雷达
void radar_close(void);

#endif