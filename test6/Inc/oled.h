#ifndef OLED_H
#define OLED_H

#include <stdint.h>

// I2C配置
#define OLED_ADDR       0x3C
#define OLED_I2C_BUS    2

// 屏幕尺寸
#define OLED_WIDTH      128
#define OLED_HEIGHT     64

// 初始化
int oled_init(void);
void oled_close(void);
void oled_clear(void);
void oled_refresh(void);

// 基础显示函数
void oled_draw_pixel(uint8_t x, uint8_t y, uint8_t color);

// 类似博客风格的显示函数
void oled_show_char(uint8_t x, uint8_t y, uint8_t ch);
void oled_show_string(uint8_t x, uint8_t y, const char *str);
void oled_show_float(uint8_t x, uint8_t y, float num, uint8_t precision);
void oled_show_int(uint8_t x, uint8_t y, int num);
void oled_show_chinese(uint8_t x, uint8_t y, uint8_t index);

#endif