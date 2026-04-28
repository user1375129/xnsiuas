#include "esp8266.h"
#include "config.h"
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <fcntl.h>
#include <termios.h>
#include <sys/select.h>
#include <pthread.h>

static ESP8266Controller g_esp8266_ctrl = {
    .serial_fd = -1,
    .wifi_connected = 0,
    .server_connected = 0,
    .last_cmd_type = AT_NONE,
    .serial_mutex = PTHREAD_MUTEX_INITIALIZER
};

static int serial_open(const char *port, int baudrate)
{
    struct termios options;
    int fd;
    
    fd = open(port, O_RDWR | O_NOCTTY | O_NDELAY);
    if (fd < 0) {
        perror("打开串口失败");
        return -1;
    }
    
    fcntl(fd, F_SETFL, 0);
    
    tcgetattr(fd, &options);
    cfsetispeed(&options, baudrate);
    cfsetospeed(&options, baudrate);
    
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

static int send_at_command(ESP8266Controller *ctrl, const char *cmd, ATCmdType type, int wait_ms)
{
    if (ctrl->serial_fd < 0) return -1;
    
    pthread_mutex_lock(&ctrl->serial_mutex);
    
    ctrl->last_cmd_type = type;
    write(ctrl->serial_fd, cmd, strlen(cmd));
    write(ctrl->serial_fd, "\r\n", 2);
    tcdrain(ctrl->serial_fd);
    
    pthread_mutex_unlock(&ctrl->serial_mutex);
    
    if (wait_ms > 0) {
        usleep(wait_ms * 1000);
    }
    return 0;
}

static int read_response(ESP8266Controller *ctrl, char *buf, int buf_size, int timeout_ms)
{
    fd_set fds;
    struct timeval tv;
    int ret;
    
    FD_ZERO(&fds);
    FD_SET(ctrl->serial_fd, &fds);
    tv.tv_sec = timeout_ms / 1000;
    tv.tv_usec = (timeout_ms % 1000) * 1000;
    
    ret = select(ctrl->serial_fd + 1, &fds, NULL, NULL, &tv);
    if (ret > 0 && FD_ISSET(ctrl->serial_fd, &fds)) {
        ret = read(ctrl->serial_fd, buf, buf_size - 1);
        if (ret > 0) {
            buf[ret] = '\0';
            return ret;
        }
    }
    return 0;
}

static int wait_for_response(ESP8266Controller *ctrl, const char *expected, int timeout_ms)
{
    char buf[512];
    int elapsed = 0;
    
    while (elapsed < timeout_ms) {
        if (read_response(ctrl, buf, sizeof(buf), 100) > 0) {
            if (strstr(buf, expected) != NULL) {
                return 0;
            }
        }
        elapsed += 100;
    }
    return -1;
}

static void clear_buffer(ESP8266Controller *ctrl)
{
    char buf[256];
    int count = 0;
    while (read_response(ctrl, buf, sizeof(buf), 50) > 0 && count < 20) {
        count++;
    }
}

int esp8266_init(const char *port, int baudrate)
{
    int retry = 3;
    
    g_esp8266_ctrl.serial_fd = serial_open(port, baudrate);
    if (g_esp8266_ctrl.serial_fd < 0) return -1;
    
    // 清空缓冲区，等待模块稳定
    clear_buffer(&g_esp8266_ctrl);
    sleep(2);
    clear_buffer(&g_esp8266_ctrl);
    
    // 测试AT命令（增加重试）
    int at_ok = 0;
    for (int i = 0; i < retry; i++) {
        send_at_command(&g_esp8266_ctrl, "AT", AT_NONE, 500);
        if (wait_for_response(&g_esp8266_ctrl, "OK", 2000) == 0) {
            at_ok = 1;
            break;
        }
        clear_buffer(&g_esp8266_ctrl);
    }
    
    if (!at_ok) {
        printf("ESP8266 AT命令测试失败\n");
        close(g_esp8266_ctrl.serial_fd);
        g_esp8266_ctrl.serial_fd = -1;
        return -1;
    }
    
    // 关闭回显
    send_at_command(&g_esp8266_ctrl, "ATE0", AT_NONE, 500);
    wait_for_response(&g_esp8266_ctrl, "OK", 1000);
    
    // 设置为STA模式
    send_at_command(&g_esp8266_ctrl, "AT+CWMODE=1", AT_CWMODE, 500);
    wait_for_response(&g_esp8266_ctrl, "OK", 1000);
    
    // 查询当前WiFi状态
    send_at_command(&g_esp8266_ctrl, "AT+CWJAP?", AT_NONE, 500);
    usleep(500000);
    char buf[256];
    if (read_response(&g_esp8266_ctrl, buf, sizeof(buf), 1000) > 0) {
        if (strstr(buf, "+CWJAP") != NULL) {
            g_esp8266_ctrl.wifi_connected = 1;
            printf("ESP8266已自动连接WiFi\n");
        }
    }
    
    printf("ESP8266初始化成功\n");
    return 0;
}

void esp8266_reset(ESP8266Controller *ctrl)
{
    if (!ctrl) ctrl = &g_esp8266_ctrl;
    send_at_command(ctrl, "AT+RST", AT_RST, 500);
    wait_for_response(ctrl, "ready", 3000);
    ctrl->wifi_connected = 0;
    ctrl->server_connected = 0;
}

int esp8266_connect_wifi(ESP8266Controller *ctrl, const char *ssid, const char *password)
{
    char cmd[256];
    char buf[512];
    int retry = 3;
    
    if (!ctrl) ctrl = &g_esp8266_ctrl;
    
    // 如果已经连接，直接返回成功
    if (ctrl->wifi_connected) {
        printf("WiFi已连接\n");
        return 0;
    }
    
    printf("正在连接WiFi: %s\n", ssid);
    
    while (retry--) {
        /*// 使用 AT+CWJAP_DEF 保存WiFi配置到flash
        snprintf(cmd, sizeof(cmd), "AT+CWJAP_DEF=\"%s\",\"%s\"", ssid, password);
        send_at_command(ctrl, cmd, AT_CWJAP, 3000);
        
        // 同时检测 WIFI CONNECTED 和 ALREADY CONNECTED
        if (wait_for_response(ctrl, "WIFI CONNECTED", 10000) == 0 ||
            wait_for_response(ctrl, "ALREADY CONNECTED", 5000) == 0) {
            ctrl->wifi_connected = 1;
            printf("WiFi连接成功，配置已保存到flash\n");
            return 0;
        }*/
        
        snprintf(cmd, sizeof(cmd), "AT+CWJAP=\"%s\",\"%s\"", ssid, password);
        printf("发送命令: %s\n", cmd);
        send_at_command(ctrl, cmd, AT_CWJAP, 3000);
        
        // 等待模块处理
        printf("等待WiFi连接...\n");
        
        int elapsed = 0;
        int connected = 0;
        
        while (elapsed < 10000) {
            if (read_response(ctrl, buf, sizeof(buf), 500) > 0) {
                printf("收到: %s\n", buf);
                
                if (strstr(buf, "WIFI CONNECTED") != NULL ||
                    strstr(buf, "ALREADY CONNECTED") != NULL ||
                    strstr(buf, "CONNECT") != NULL) {
                    connected = 1;
                    break;
                }
                
                if (strstr(buf, "FAIL") != NULL) {
                    printf("连接失败\n");
                    break;
                }
            }
            elapsed += 500;
        }
        
        if (connected) {
            ctrl->wifi_connected = 1;
            printf("WiFi连接成功\n");
            return 0;
        }
        
        printf("连接失败，重试中...\n");
        clear_buffer(ctrl);
        usleep(1000000);
    }
    
    ctrl->wifi_connected = 0;
    printf("WiFi连接失败\n");
    return -1;
}

void esp8266_disconnect_wifi(ESP8266Controller *ctrl)
{
    if (!ctrl) ctrl = &g_esp8266_ctrl;
    send_at_command(ctrl, "AT+CWQAP", AT_CWQAP, 500);
    wait_for_response(ctrl, "OK", 2000);
    ctrl->wifi_connected = 0;
    ctrl->server_connected = 0;
}

int esp8266_connect_server(ESP8266Controller *ctrl, const char *ip, int port)
{
    char cmd[256];
    int retry = 3;
    
    if (!ctrl) ctrl = &g_esp8266_ctrl;
    
    // 先断开可能存在的旧连接
    send_at_command(ctrl, "AT+CIPCLOSE", AT_CIPCLOSE, 500);
    usleep(500000);
    
    printf("正在连接服务器: %s:%d\n", ip, port);
    
    while (retry--) {
        snprintf(cmd, sizeof(cmd), "AT+CIPSTART=\"TCP\",\"%s\",%d", ip, port);
        send_at_command(ctrl, cmd, AT_CIPSTART, 2000);
        
        if (wait_for_response(ctrl, "CONNECT", 5000) == 0) {
            ctrl->server_connected = 1;
            printf("服务器连接成功\n");
            return 0;
        }
    }
    
    ctrl->server_connected = 0;
    printf("服务器连接失败\n");
    return -1;
}

void esp8266_disconnect_server(ESP8266Controller *ctrl)
{
    if (!ctrl) ctrl = &g_esp8266_ctrl;
    send_at_command(ctrl, "AT+CIPCLOSE", AT_CIPCLOSE, 500);
    wait_for_response(ctrl, "CLOSED", 2000);
    ctrl->server_connected = 0;
}

int esp8266_send_data(ESP8266Controller *ctrl, const char *data)
{
    char cmd[64];
    int data_len = strlen(data);
    
    if (!ctrl) ctrl = &g_esp8266_ctrl;
    
    if (ctrl->serial_fd < 0 || !ctrl->server_connected) return -1;
    
    snprintf(cmd, sizeof(cmd), "AT+CIPSEND=%d", data_len);
    send_at_command(ctrl, cmd, AT_CIPSEND, 500);
    
    usleep(500000);  // 等待">"提示符
    
    pthread_mutex_lock(&ctrl->serial_mutex);
    write(ctrl->serial_fd, data, data_len);
    tcdrain(ctrl->serial_fd);
    pthread_mutex_unlock(&ctrl->serial_mutex);
    
    usleep(500000);
    
    return (wait_for_response(ctrl, "SEND OK", 2000) == 0) ? 0 : -1;
}

int esp8266_is_wifi_connected(ESP8266Controller *ctrl)
{
    if (!ctrl) ctrl = &g_esp8266_ctrl;
    return ctrl->wifi_connected;
}

int esp8266_is_server_connected(ESP8266Controller *ctrl)
{
    if (!ctrl) ctrl = &g_esp8266_ctrl;
    return ctrl->server_connected;
}

void esp8266_close(ESP8266Controller *ctrl)
{
    if (!ctrl) ctrl = &g_esp8266_ctrl;
    
    if (ctrl->serial_fd >= 0) {
        esp8266_disconnect_server(ctrl);
        esp8266_disconnect_wifi(ctrl);
        close(ctrl->serial_fd);
        ctrl->serial_fd = -1;
    }
}

ESP8266Controller* esp8266_get_controller(void)
{
    return &g_esp8266_ctrl;
}