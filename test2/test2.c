#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <signal.h>
#include <time.h>

// GPIO引脚定义
#define LED_GPIO      85
#define BUTTON_GPIO   83
#define GPIO_CHIP     0

// 个人信息
#define STUDENT_NAME "陈湘"
#define STUDENT_ID   "202340700111"

int running = 1;
int interval = 5;           // 初始间隔5秒
int press_cnt = 0;          // 按键次数
int led_state = 0;           // LED状态
time_t last_time;            // 上次改变时间

// Ctrl+C退出
void sigint_handler(int sig) { running = 0; }

// LED控制
void led_set(int on) {
    FILE *fp = fopen("/sys/class/leds/led1/brightness", "w");
    if (fp) {
        fprintf(fp, "%d", on ? 1 : 0);
        fclose(fp);
        led_state = on;
    }
}

// 初始化LED
void led_init() {
    FILE *fp = fopen("/sys/class/leds/led1/trigger", "w");
    if (fp) { fprintf(fp, "none"); fclose(fp); }
    led_set(0);
    last_time = time(NULL);
}

// 读取按键
int key_read() {
    char cmd[64], buf[8];
    sprintf(cmd, "gpioget %d %d", GPIO_CHIP, BUTTON_GPIO);
    FILE *fp = popen(cmd, "r");
    if (!fp) return -1;
    int val = fgets(buf, sizeof(buf), fp) ? atoi(buf) : -1;
    pclose(fp);
    return val;
}

// 按键处理
void key_press() {
    press_cnt++;
    // 根据按键次数切换间隔
    switch (press_cnt % 3) {
        case 1:  // 第1次按键
            interval = 10;
            break;
        case 2:  // 第2次按键
            interval = 15;
            break;
        case 0:  // 第3次按键
            interval = 5;
            break;
    }
    char t[32];
    time_t now = time(NULL);
    strftime(t, sizeof(t), "%Y-%m-%d %H:%M:%S", localtime(&now));
    printf("\n[%s] 按键按下 - 切换到%d秒 \n", t, interval);
    
    last_time = now;
    led_set(!led_state);  // 立即翻转
}

int main() {
    signal(SIGINT, sigint_handler);
    led_init();
    
    printf("=== LED控制实验 === [%s %s]\n", STUDENT_NAME, STUDENT_ID);
    printf("按键: GPIO%d 间隔:5→10→15→5循环\n\n", BUTTON_GPIO);
    
    int last_key = 1;
    while (running) {
        time_t now = time(NULL);
        
        // 按键检测
        int key = key_read();
        if (key == 0 && last_key == 1) {
            usleep(50000);
            if (key_read() == 0) {
                key_press();
                while (running && key_read() == 0) usleep(20000);
            }
        }
        last_key = key;
        
        // 时间到切换LED
        if (now - last_time >= interval) {
            led_set(!led_state);
            char t[32];
            strftime(t, sizeof(t), "%Y-%m-%d %H:%M:%S", localtime(&now));
            printf("[%s] LED %s [%s %s]\n", 
                   t, led_state ? "点亮" : "熄灭", 
                   STUDENT_NAME, STUDENT_ID);
            last_time = now;
        }
        
        usleep(100000);  // 100ms
    }
    
    led_set(0);
    return 0;
}