#include "gpio.h"
#include "config.h"
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <string.h>

// ========== LED控制（使用sysfs方式）==========
void led_init(void)
{
    FILE *fp;
    
    // 设置LED触发器为none
    fp = fopen(LED_TRIGGER, "w");
    if (fp) {
        fprintf(fp, "none");
        fclose(fp);
    }
    
    // 初始关闭LED
    fp = fopen(LED_BRIGHTNESS, "w");
    if (fp) {
        fprintf(fp, "0");
        fclose(fp);
    }
}

void led_set(int on)
{
    FILE *fp = fopen(LED_BRIGHTNESS, "w");
    if (fp) {
        fprintf(fp, "%d", on ? 1 : 0);
        fclose(fp);
    }
}

void led_on(void)
{
    led_set(1);
}

void led_off(void)
{
    led_set(0);
}

void led_toggle(void)
{
    FILE *fp = fopen(LED_BRIGHTNESS, "r");
    if (fp) {
        int val;
        fscanf(fp, "%d", &val);
        fclose(fp);
        led_set(val ? 0 : 1);
    }
}

void led_blink_once(void)
{
    led_on();
    usleep(100000);  // 100ms
    led_off();
}

// ========== 按键读取 ==========
int k2_read(void)
{
    char cmd[64];
    char buf[8];
    
    snprintf(cmd, sizeof(cmd), KEY_CMD, GPIO_CHIP, KEY2_PIN);
    
    FILE *fp = popen(cmd, "r");
    if (!fp) {
        return -1;
    }
    
    if (!fgets(buf, sizeof(buf), fp)) {
        pclose(fp);
        return -1;
    }
    
    pclose(fp);
    
    // 返回按键状态（0表示按下，1表示释放）
    return atoi(buf);
}

// ========== GPIO初始化 ==========
int gpio_init(void)
{
    led_init();
    return 0;
}

void gpio_cleanup(void)
{
    led_set(0);
}