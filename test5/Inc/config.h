#ifndef CONFIG_H
#define CONFIG_H

#include <stdint.h>
#include <stdbool.h>

// ========== LED配置（使用sysfs方式）==========
#define LED_BRIGHTNESS  "/sys/class/leds/led1/brightness"
#define LED_TRIGGER     "/sys/class/leds/led1/trigger"

// ========== 按键配置（使用gpio工具）==========
#define GPIO_CHIP       0
#define KEY2_PIN        83          // K2按键引脚（根据实际电路修改）
#define KEY_CMD         "gpioget %d %d"

// ========== SHT30温湿度传感器 ==========
#define I2C_DEV         "/dev/i2c-3"    // I2C总线设备
#define SHT30_ADDR      0x44            // SHT30 I2C地址

// ========== 光敏传感器 ==========
#define ADC_DEV         "/sys/bus/iio/devices/iio:device0/in_voltage0_raw"

// ========== ESP8266 WiFi模块配置 ==========
#define ESP8266_DEVICE  "/dev/ttyS1"    // ESP8266连接的串口
#define ESP8266_BAUDRATE 115200

// ========== WiFi和服务器配置 ==========
#define WIFI_SSID       "go"                // WiFi名称
#define WIFI_PASSWORD   "12345678"          // WiFi密码
#define SERVER_IP       "192.168.79.110"    // PC机IP地址
#define SERVER_PORT     8082                // 服务器端口

// ========== oled屏 ==========
#define OLED_I2C_BUS    2               // OLED使用的I2C总线（I2C2）

// ========== 雷达 ==========
#define RADAR_UART_DEV  "/dev/ttyS3"      // 雷达连接的串口（接UART3_RXD）
#define RADAR_UART_BAUD 115200            // 默认波特率

// ========== 采集配置 ==========
#define COLLECT_INTERVAL 6   // 采集间隔4秒

// ========== 开发者信息 ==========
#define DEVELOPER_NAME  "陈湘"
#define DEVELOPER_ID    "202340700111"

#endif