#include "radar.h"
#include "config.h"
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>
#include <unistd.h>
#include <fcntl.h>
#include <termios.h>
#include <errno.h>
#include <pthread.h>

static int radar_uart_fd = -1;
static pthread_mutex_t radar_mutex = PTHREAD_MUTEX_INITIALIZER;
static RadarData last_data = {0};
static time_t last_update_time = 0;

// 用于合并 ON 和 Range 数据
static int last_on_status = 0;
static int last_distance_cm = 0;

// 串口初始化
static int uart_init(const char *port, int baudrate)
{
    struct termios options;
    int fd;
    
    fd = open(port, O_RDWR | O_NOCTTY | O_NDELAY);
    if (fd < 0) {
        printf("雷达串口打开失败: %s\n", port);
        return -1;
    }
    
    fcntl(fd, F_SETFL, 0);
    
    tcgetattr(fd, &options);
    
    // 设置波特率
    speed_t speed;
    switch(baudrate) {
        case 9600: speed = B9600; break;
        case 19200: speed = B19200; break;
        case 38400: speed = B38400; break;
        case 57600: speed = B57600; break;
        case 115200: speed = B115200; break;
        default: speed = B115200;
    }
    cfsetispeed(&options, speed);
    cfsetospeed(&options, speed);
    
    options.c_cflag |= (CLOCAL | CREAD);
    options.c_cflag &= ~PARENB;
    options.c_cflag &= ~CSTOPB;
    options.c_cflag &= ~CSIZE;
    options.c_cflag |= CS8;
    options.c_cflag &= ~CRTSCTS;
    
    options.c_lflag &= ~(ICANON | ECHO | ECHOE | ISIG);
    options.c_iflag &= ~(IXON | IXOFF | IXANY);
    options.c_iflag &= ~(INLCR | ICRNL);
    options.c_oflag &= ~OPOST;
    
    options.c_cc[VMIN] = 0;
    options.c_cc[VTIME] = 10;
    
    tcsetattr(fd, TCSANOW, &options);
    tcflush(fd, TCIOFLUSH);
    
    return fd;
}

// 解析雷达ASCII数据
static void parse_radar_line(const char *buffer)
{
    int distance_cm = -1;
    int has_on = -1;
    
    // 检查是否包含 "ON"（有人）
    if (strstr(buffer, "ON") != NULL) {
        has_on = 1;
    }
    
    // 检查是否包含 "OFF"（无人）
    if (strstr(buffer, "OFF") != NULL) {
        has_on = 0;
    }
    
    // 查找 "Range" 字段获取距离（直接是厘米）
    char *range_ptr = strstr(buffer, "Range");
    if (range_ptr != NULL) {
        range_ptr += 5;
        while (*range_ptr == ' ' || *range_ptr == '\t') range_ptr++;
        distance_cm = atoi(range_ptr);
    }
    
    pthread_mutex_lock(&radar_mutex);
    
    // 更新状态
    if (has_on != -1) {
        last_on_status = (has_on == 1);
        last_data.motion_detected = last_on_status;
    }
    
    // 更新距离
    if (distance_cm >= 0) {
        last_distance_cm = distance_cm;
        last_data.distance = distance_cm;
    } else if (last_on_status) {
        last_data.distance = last_distance_cm;
    } else {
        last_data.distance = 0;
    }
    
    // 计算信号强度
    if (last_data.motion_detected && last_data.distance > 0) {
        if (last_data.distance < 50) {
            last_data.signal_strength = 100;
        } else if (last_data.distance < 100) {
            last_data.signal_strength = 90;
        } else if (last_data.distance < 150) {
            last_data.signal_strength = 80;
        } else if (last_data.distance < 200) {
            last_data.signal_strength = 70;
        } else if (last_data.distance < 300) {
            last_data.signal_strength = 60;
        } else if (last_data.distance < 400) {
            last_data.signal_strength = 50;
        } else if (last_data.distance < 500) {
            last_data.signal_strength = 40;
        } else {
            last_data.signal_strength = 30;
        }
    } else {
        last_data.signal_strength = 0;
    }
    
    last_update_time = time(NULL);
    
    pthread_mutex_unlock(&radar_mutex);
}

// 串口读取线程
static void *radar_read_thread(void *arg)
{
    char line_buffer[256];
    int line_pos = 0;
    unsigned char ch;
    int n;
    
    while (radar_uart_fd >= 0) {
        n = read(radar_uart_fd, &ch, 1);
        
        if (n > 0) {
            if (ch == '\n' || ch == '\r') {
                if (line_pos > 0) {
                    line_buffer[line_pos] = '\0';
                    parse_radar_line(line_buffer);
                    line_pos = 0;
                }
            } 
            else if (ch >= 32 && ch < 127 && line_pos < sizeof(line_buffer) - 1) {
                line_buffer[line_pos++] = ch;
            }
        } else {
            usleep(10000);
        }
    }
    
    return NULL;
}

static pthread_t radar_thread;
static int thread_running = 0;

// 初始化雷达
int radar_init(void)
{
    radar_uart_fd = uart_init(RADAR_UART_DEV, RADAR_UART_BAUD);
    if (radar_uart_fd < 0) {
        printf("雷达初始化失败: 无法打开串口 %s\n", RADAR_UART_DEV);
        return -1;
    }
    
    last_on_status = 0;
    last_distance_cm = 0;
    memset(&last_data, 0, sizeof(RadarData));
    
    if (!thread_running) {
        if (pthread_create(&radar_thread, NULL, radar_read_thread, NULL) == 0) {
            thread_running = 1;
        } else {
            printf("雷达读取线程启动失败\n");
            close(radar_uart_fd);
            radar_uart_fd = -1;
            return -1;
        }
    }
    
    tcflush(radar_uart_fd, TCIOFLUSH);
    sleep(1);
    
    printf("雷达初始化完成\n");
    return 0;
}

// 读取雷达数据
RadarData radar_read(void)
{
    RadarData data = {0};
    
    pthread_mutex_lock(&radar_mutex);
    memcpy(&data, &last_data, sizeof(RadarData));
    pthread_mutex_unlock(&radar_mutex);
    
    // 如果超过3秒没有更新，认为无信号
    time_t now = time(NULL);
    if (now - last_update_time > 3) {
        data.motion_detected = false;
        data.signal_strength = 0;
        data.distance = 0;
    }
    
    return data;
}

// 获取运动状态字符串
const char* radar_get_status_str(bool detected)
{
    return detected ? "有人" : "没人";
}

// 获取雷达数据字符串
void radar_get_data_string(char* buffer, int buf_size, const RadarData* data)
{
    if (data->motion_detected) {
        if (data->distance > 0) {
            snprintf(buffer, buf_size, "有人 %dcm", data->distance);
        } else {
            snprintf(buffer, buf_size, "有人");
        }
    } else {
        snprintf(buffer, buf_size, "没人");
    }
}

// 关闭雷达
void radar_close(void)
{
    thread_running = 0;
    if (radar_uart_fd >= 0) {
        close(radar_uart_fd);
        radar_uart_fd = -1;
    }
}