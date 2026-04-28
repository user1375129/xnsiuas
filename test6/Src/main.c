#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <signal.h>
#include <pthread.h>
#include <time.h>
#include <termios.h>
#include <fcntl.h>
#include <math.h>
#include "config.h"
#include "sht30.h"
#include "light.h"
#include "esp8266.h"
#include "database.h"
#include "gpio.h"
#include "oled.h"
#include "radar.h"

// 全局变量
volatile sig_atomic_t running = 1;
volatile int state = 0;  // 0-停止, 1-采集中
pthread_mutex_t lock = PTHREAD_MUTEX_INITIALIZER;
struct termios old_termios;
ESP8266Controller *g_esp8266 = NULL;

// ========== 按键读取函数 ==========
int key_read(void)
{
    char cmd[64];
    char buf[8];
    
    snprintf(cmd, sizeof(cmd), KEY_CMD, GPIO_CHIP, KEY2_PIN);
    
    FILE *fp = popen(cmd, "r");
    if (!fp) return -1;
    
    if (!fgets(buf, sizeof(buf), fp)) {
        pclose(fp);
        return -1;
    }
    
    pclose(fp);
    return atoi(buf);
}

// ========== 终端设置 ==========
void set_terminal_raw(void)
{
    tcgetattr(STDIN_FILENO, &old_termios);
    struct termios raw = old_termios;
    raw.c_lflag &= ~(ICANON | ECHO);
    raw.c_cc[VMIN] = 1;
    raw.c_cc[VTIME] = 0;
    tcsetattr(STDIN_FILENO, TCSANOW, &raw);
}

void restore_terminal(void)
{
    tcsetattr(STDIN_FILENO, TCSANOW, &old_termios);
}

void show_developer_info(void)
{
    printf("\n系统退出\n");
    printf("%s %s\n\n", DEVELOPER_NAME, DEVELOPER_ID);
}

// ========== LED闪烁线程 ==========
void *led_thread_func(void *arg)
{
    int led_on = 0;
    
    while (running) {
        pthread_mutex_lock(&lock);
        int blink = (state == 1);
        pthread_mutex_unlock(&lock);
        
        if (blink) {
            led_on = !led_on;
            led_set(led_on);
            usleep(500000);  // 500ms闪烁一次
        } else {
            if (led_on) {
                led_set(0);
                led_on = 0;
            }
            usleep(100000);
        }
    }
    led_set(0);
    return NULL;
}

// ========== 按键检测线程 ==========
void *key_thread_func(void *arg)
{
    int last_key = 1;
    
    while (running) {
        int key = key_read();
        
        // 检测下降沿（按下瞬间）
        if (key == 0 && last_key == 1) {
            usleep(50000);  // 消抖
            if (key_read() == 0) {
                pthread_mutex_lock(&lock);
                state = (state == 0) ? 1 : 0;
                
                if (state == 1) {
                    printf("\r\n[系统] 开始数据采集\r\n");
                } else {
                    printf("\r\n[系统] 停止数据采集...\r\n");
                    oled_clear();
                    oled_show_chinese(0, 0, 5);     // "停"
                    oled_show_chinese(16, 0, 6);     // "止"
                    oled_show_chinese(32, 0, 11);     // "采"
                    oled_show_chinese(48, 0, 12);     // "集"
                    oled_refresh();
                }
                pthread_mutex_unlock(&lock);
                
                // 等待按键释放
                while (running && key_read() == 0) {
                    usleep(20000);
                }
            }
        }
        last_key = key;
        usleep(50000);
    }
    return NULL;
}

// ========== 数据采集线程 ==========
void *collect_thread_func(void *arg)
{
    int i2c_fd = *(int *)arg;
    float temp = 0, humi = 0;
    int light_adc = 0, lux = 0;
    RadarData radar_data;
    
    // 初始化雷达
    radar_init();
    // 初始化SHT30
    if (i2c_fd >= 0) {
        if (sht30_init(i2c_fd) != 0) {
            printf("SHT30初始化失败\n");
        }
    }
    
    while (running) {
        pthread_mutex_lock(&lock);
        int collecting = (state == 1);
        pthread_mutex_unlock(&lock);
        
        if (collecting) {
            // 读取光敏传感器
            if (light_read(&light_adc) == 0) {
                lux = light_adc_to_lux(light_adc);
                printf("光照强度: %d lux\n", lux);
            } else {
                printf("光照传感器: 读取失败\n");
                lux = -1;
            }
            
            // 读取温湿度
            if (i2c_fd >= 0 && sht30_read_data(i2c_fd, &temp, &humi) == 0) {
                printf("温度: %.2f°C, 湿度: %.2f%%\n", temp, humi);
            } else {
                printf("温湿度传感器: 读取失败\n");
                temp = -1;
                humi = -1;
            }

            // 读取雷达数据
            radar_data = radar_read();
            if (radar_data.motion_detected) {
                printf("雷达: 检测到人, 距离: %dcm\n", radar_data.distance);
            } else {
                printf("雷达: 没人\n");
            }

            // 通过WiFi上传数据
            // 如果有运动，发送距离值；否则发送0
            int send_distance = radar_data.motion_detected ? radar_data.distance : 0;
            if (g_esp8266 && esp8266_is_server_connected(g_esp8266)) {
                if (database_send_data(temp, humi, lux, send_distance, radar_data.motion_detected) == 0) {
                    printf("[WiFi] 数据已发送到服务器\n");
                } else {
                    printf("[WiFi] 数据发送失败\n");
                }
            } else if (g_esp8266 && !esp8266_is_wifi_connected(g_esp8266)) {
                printf("[WiFi] WiFi未连接，尝试重新连接...\n");
                esp8266_connect_wifi(g_esp8266, WIFI_SSID, WIFI_PASSWORD);
                if (esp8266_is_wifi_connected(g_esp8266)) {
                    esp8266_connect_server(g_esp8266, SERVER_IP, SERVER_PORT);
                }
            } else {
                printf("[WiFi] 服务器未连接\n");
            }
            printf("\n");

            //oled屏显示
            if (temp >= 0 && humi >= 0 && lux >= 0) {
                oled_clear();
    
                // 第一行：温度
                oled_show_chinese(0, 0, 0);      // "温"
                oled_show_chinese(16, 0, 2);     // "度"
                oled_show_string(32, 0, ":");
                oled_show_float(48, 0, temp, 2);
                oled_show_string(96, 0, "C");
                // 第二行：湿度
                oled_show_chinese(0, 16, 1);     // "湿"
                oled_show_chinese(16, 16, 2);     // "度"
                oled_show_string(32, 16, ":");
                oled_show_float(48, 16, humi, 2);
                oled_show_string(96, 16, "%");
                // 第三行：光照
                oled_show_chinese(0, 32, 3);     // "光"
                oled_show_chinese(16, 32, 4);     // "照"
                oled_show_string(32, 32, ":");
                oled_show_int(48, 32, lux);
                oled_show_string(96, 32, "lx");
                //雷达
                if (radar_data.motion_detected) {
                    oled_show_chinese(0, 48, 13);     // "雷"
                    oled_show_chinese(16, 48, 14);     // "达"
                    oled_show_string(32, 48, ":");
                    oled_show_int(48, 48, send_distance);
                    oled_show_string(96, 48, "cm");
                } else {
                    oled_show_chinese(0, 48, 13);     // "雷"
                    oled_show_chinese(16, 48, 14);     // "达"
                    oled_show_string(32, 48, ":");
                    oled_show_chinese(48, 48, 15);     // "没"
                    oled_show_chinese(64, 48, 16);     // "人"
                }
    
                oled_refresh();
            }
        }
        
        sleep(COLLECT_INTERVAL);
    }
    return NULL;
}

// ========== 主函数 ==========
int main(void)
{
    pthread_t tid_led, tid_key, tid_collect;
    int i2c_fd = -1;
    char ch;
    
    // 注册信号处理
    signal(SIGINT, SIG_IGN);  // 忽略Ctrl+C，用Q键退出
    
    // 初始化GPIO（包含LED初始化）
    if (gpio_init() != 0) {
        printf("GPIO初始化失败\n");
    }
    
    // 修复ADC权限
    if (access(ADC_DEV, R_OK) != 0) {
        system("chmod 666 " ADC_DEV);
    }
    
    // 初始化I2C
    i2c_fd = i2c_init();
    if (oled_init() == 0) {
        printf("OLED初始化成功\n");

        oled_clear();
        oled_show_chinese(0, 0, 7);     // "开"
        oled_show_chinese(16, 0, 8);     // "始"
        oled_show_chinese(32, 0, 11);     // "采"
        oled_show_chinese(48, 0, 12);     // "集"
        oled_show_chinese(0, 16, 9);     // "请"
        oled_show_chinese(16, 16, 10);     // "按"
        oled_show_string(32, 16, "K2");
        oled_refresh();
    } else {
        printf("OLED初始化失败\n");
    }
    
    // 初始化ESP8266 WiFi模块
    printf("正在初始化ESP8266...\n");
    if (esp8266_init(ESP8266_DEVICE, ESP8266_BAUDRATE) == 0) {
        g_esp8266 = esp8266_get_controller();
        
        // 连接WiFi
        printf("正在连接WiFi: %s...\n", WIFI_SSID);
        if (esp8266_connect_wifi(g_esp8266, WIFI_SSID, WIFI_PASSWORD) == 0) {
            printf("WiFi连接成功\n");
            
            // 连接服务器
            printf("正在连接服务器: %s:%d...\n", SERVER_IP, SERVER_PORT);
            if (esp8266_connect_server(g_esp8266, SERVER_IP, SERVER_PORT) == 0) {
                printf("服务器连接成功\n");
            } else {
                printf("服务器连接失败\n");
            }
        } else {
            printf("WiFi连接失败\n");
        }
    } else {
        printf("ESP8266初始化失败，将无法上传数据\n");
        g_esp8266 = NULL;
    }
    
    // 创建线程
    pthread_create(&tid_led, NULL, led_thread_func, NULL);
    pthread_create(&tid_key, NULL, key_thread_func, NULL);
    pthread_create(&tid_collect, NULL, collect_thread_func, &i2c_fd);
    
    // 设置终端原始模式
    set_terminal_raw();
    
    printf("\n系统就绪，按K2键开始采集，按Q键退出...\n\n");
    
    // 主循环检测退出键
    while (running) {
        if (read(STDIN_FILENO, &ch, 1) > 0) {
            if (ch == 'q' || ch == 'Q') {
                running = 0;
                break;
            }
        }
        usleep(100000);
    }
    
    // 恢复终端设置
    restore_terminal();
    
    // 等待线程结束
    pthread_join(tid_led, NULL);
    pthread_join(tid_key, NULL);
    pthread_join(tid_collect, NULL);
    
    // 清理资源
    if (i2c_fd >= 0) {
        close(i2c_fd);
    }
    if (g_esp8266) {
        esp8266_close(g_esp8266);
    }
    gpio_cleanup();
    oled_close();
    radar_close();
    
    // 显示开发者信息
    show_developer_info();
    
    return 0;
}