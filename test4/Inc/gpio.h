#ifndef GPIO_H
#define GPIO_H

#include <stdbool.h>

// LED控制函数（使用sysfs方式）
void led_init(void);
void led_set(int on);
void led_on(void);
void led_off(void);
void led_toggle(void);
void led_blink_once(void);

// 按键读取函数
int k2_read(void);

// GPIO初始化和清理
int gpio_init(void);
void gpio_cleanup(void);

#endif