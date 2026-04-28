#ifndef SHT30_H
#define SHT30_H

#include <stdint.h>

// I2C初始化
int i2c_init(void);

// SHT30初始化
int sht30_init(int fd);

// SHT30 CRC校验
uint8_t sht30_crc8(uint8_t *data, int len);

// 读取温湿度数据
int sht30_read_data(int fd, float *temp, float *humi);

#endif