#include "sht30.h"
#include "config.h"
#include <stdio.h>
#include <unistd.h>
#include <fcntl.h>
#include <sys/ioctl.h>
#include <linux/i2c-dev.h>
#include <errno.h>
#include <string.h>

int i2c_init(void)
{
    int fd = open(I2C_DEV, O_RDWR);
    if (fd < 0) {
        printf("I2C错误：打开%s失败 - %s\n", I2C_DEV, strerror(errno));
        return -1;
    }
    
    if (ioctl(fd, I2C_SLAVE, SHT30_ADDR) < 0) {
        printf("I2C错误：设置地址0x%02X失败 - %s\n", SHT30_ADDR, strerror(errno));
        close(fd);
        return -1;
    }
    
    return fd;
}

int sht30_init(int fd)
{
    unsigned char cmd[2] = {0x22, 0x36};  // 高重复性测量命令
    
    if (write(fd, cmd, 2) != 2) {
        printf("SHT30错误：初始化命令发送失败\n");
        return -1;
    }
    
    usleep(50000);
    return 0;
}

uint8_t sht30_crc8(uint8_t *data, int len)
{
    uint8_t crc = 0xFF;
    uint8_t i, j;
    
    for (i = 0; i < len; i++) {
        crc ^= data[i];
        for (j = 0; j < 8; j++) {
            if (crc & 0x80)
                crc = (crc << 1) ^ 0x31;
            else
                crc <<= 1;
        }
    }
    return crc;
}

int sht30_read_data(int fd, float *temp, float *humi)
{
    unsigned char cmd[2] = {0xE0, 0x00};  // 读取命令
    unsigned char buf[6];
    uint16_t raw_temp, raw_humi;
    
    // 发送读取命令
    if (write(fd, cmd, 2) != 2) {
        printf("SHT30错误：读取命令发送失败\n");
        return -1;
    }
    
    usleep(20000);  // 等待20ms
    
    // 读取6字节数据
    if (read(fd, buf, 6) != 6) {
        printf("SHT30错误：数据读取长度异常\n");
        return -1;
    }
    
    // CRC校验
    if (sht30_crc8(buf, 2) != buf[2]) {
        printf("SHT30错误：温度CRC校验失败\n");
        return -1;
    }
    
    if (sht30_crc8(buf + 3, 2) != buf[5]) {
        printf("SHT30错误：湿度CRC校验失败\n");
        return -1;
    }
    
    // 转换数据
    raw_temp = (buf[0] << 8) | buf[1];
    raw_humi = (buf[3] << 8) | buf[4];
    
    *temp = -45.0 + 175.0 * raw_temp / 65535.0;
    *humi = 100.0 * raw_humi / 65535.0;
    
    // 限制范围
    if (*temp < -40) *temp = -40;
    if (*temp > 125) *temp = 125;
    if (*humi < 0) *humi = 0;
    if (*humi > 100) *humi = 100;
    
    return 0;
}