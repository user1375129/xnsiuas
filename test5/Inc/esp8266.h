#ifndef ESP8266_H
#define ESP8266_H

#include <stdbool.h>
#include <pthread.h>

// AT命令类型枚举
typedef enum {
    AT_NONE = 0,
    AT_CWMODE,
    AT_CWJAP,
    AT_CWQAP,
    AT_CIPSTART,
    AT_CIPSEND,
    AT_CIPCLOSE,
    AT_RST
} ATCmdType;

// ESP8266控制器结构体
typedef struct {
    int serial_fd;                  // 串口文件描述符
    int wifi_connected;             // WiFi连接状态
    int server_connected;           // 服务器连接状态
    ATCmdType last_cmd_type;        // 上次发送的命令类型
    pthread_mutex_t serial_mutex;   // 串口互斥锁
} ESP8266Controller;

// 初始化ESP8266
int esp8266_init(const char *port, int baudrate);

// 重置模块
void esp8266_reset(ESP8266Controller *ctrl);

// 连接WiFi
int esp8266_connect_wifi(ESP8266Controller *ctrl, const char *ssid, const char *password);

// 断开WiFi
void esp8266_disconnect_wifi(ESP8266Controller *ctrl);

// 连接TCP服务器
int esp8266_connect_server(ESP8266Controller *ctrl, const char *ip, int port);

// 断开服务器连接
void esp8266_disconnect_server(ESP8266Controller *ctrl);

// 发送数据
int esp8266_send_data(ESP8266Controller *ctrl, const char *data);

// 检查WiFi连接状态
int esp8266_is_wifi_connected(ESP8266Controller *ctrl);

// 检查服务器连接状态
int esp8266_is_server_connected(ESP8266Controller *ctrl);

// 关闭ESP8266
void esp8266_close(ESP8266Controller *ctrl);

// 获取全局控制器指针
ESP8266Controller* esp8266_get_controller(void);

#endif