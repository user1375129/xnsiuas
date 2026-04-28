// oled.c - 类似博客风格的显示函数

#include "oled.h"
#include "config.h"
#include "font.h"
#include <stdio.h>
#include <unistd.h>
#include <fcntl.h>
#include <sys/ioctl.h>
#include <linux/i2c-dev.h>
#include <string.h>
#include <errno.h>

static int oled_fd = -1;
static uint8_t oled_gram[128][8];

// ========== I2C底层 ==========
static void oled_write_cmd(uint8_t cmd)
{
    uint8_t buf[2] = {0x00, cmd};
    write(oled_fd, buf, 2);
}

static void oled_write_data(uint8_t data)
{
    uint8_t buf[2] = {0x40, data};
    write(oled_fd, buf, 2);
}

static void oled_set_cursor(uint8_t page, uint8_t col)
{
    oled_write_cmd(0xB0 + page);
    oled_write_cmd(((col & 0xF0) >> 4) | 0x10);
    oled_write_cmd(col & 0x0F);
}

// 刷新显存到屏幕
void oled_refresh(void)
{
    for (int page = 0; page < 8; page++) {
        oled_set_cursor(page, 0);
        for (int col = 0; col < 128; col++) {
            oled_write_data(oled_gram[col][page]);
        }
    }
}

// 画点
void oled_draw_pixel(uint8_t x, uint8_t y, uint8_t color)
{
    if (x >= 128 || y >= 64) return;
    uint8_t page = y / 8;
    uint8_t bit = y % 8;
    if (color) {
        oled_gram[x][page] |= (1 << bit);
    } else {
        oled_gram[x][page] &= ~(1 << bit);
    }
}

// 清屏
void oled_clear(void)
{
    memset(oled_gram, 0, sizeof(oled_gram));
    oled_refresh();
}

// 显示 8x16 ASCII 字符（纵向取模）
void oled_show_char(uint8_t x, uint8_t y, uint8_t ch)
{
    int idx = get_ascii_index(ch);
    const uint8_t *data = font_8x16[idx];
    
    for (int col = 0; col < 8; col++) {
        for (int row = 0; row < 16; row++) {
            if (data[row] & (0x80 >> col)) {
                oled_draw_pixel(x + col, y + row, 1);
            }
        }
    }
}

// 显示字符串（类似博客的 OLED_ShowString）
void oled_show_string(uint8_t x, uint8_t y, const char *str)
{
    uint8_t x_pos = x;
    while (*str && x_pos < 128) {
        oled_show_char(x_pos, y, *str);
        x_pos += 8;
        str++;
    }
}

// 显示浮点数（类似博客的 OLED_ShowFloat）
void oled_show_float(uint8_t x, uint8_t y, float num, uint8_t precision)
{
    char buf[32];
    snprintf(buf, sizeof(buf), "%.*f", precision, num);
    oled_show_string(x, y, buf);
}

// 显示整数
void oled_show_int(uint8_t x, uint8_t y, int num)
{
    char buf[16];
    snprintf(buf, sizeof(buf), "%d", num);
    oled_show_string(x, y, buf);
}

// 显示 16x16 中文字符（纵向取模）
void oled_show_chinese(uint8_t x, uint8_t y, uint8_t index)
{
    //if (index >= 5) return;  // 温、湿、度、光、照
    const uint8_t *data = chinese_16x16[index];
    
    for (int col = 0; col < 16; col++) {
        uint8_t byte_high = data[col * 2];
        uint8_t byte_low = data[col * 2 + 1];
        
        for (int row = 0; row < 8; row++) {
            if (byte_high & (0x01 << row)) {
                oled_draw_pixel(x + col, y + row, 1);
            }
            if (byte_low & (0x01 << row)) {
                oled_draw_pixel(x + col, y + 8 + row, 1);
            }
        }
    }
}

// ========== OLED初始化 ==========
int oled_init(void)
{
    char i2c_device[32];
    snprintf(i2c_device, sizeof(i2c_device), "/dev/i2c-%d", OLED_I2C_BUS);
    
    oled_fd = open(i2c_device, O_RDWR);
    if (oled_fd < 0) return -1;
    
    if (ioctl(oled_fd, I2C_SLAVE, OLED_ADDR) < 0) {
        close(oled_fd);
        return -1;
    }
    
    usleep(100000);
    oled_write_cmd(0xAE);
    oled_write_cmd(0xD5); oled_write_cmd(0x80);
    oled_write_cmd(0xA8); oled_write_cmd(0x3F);
    oled_write_cmd(0xD3); oled_write_cmd(0x00);
    oled_write_cmd(0x40);
    oled_write_cmd(0x8D); oled_write_cmd(0x14);
    oled_write_cmd(0x20); oled_write_cmd(0x00);
    oled_write_cmd(0xA1);
    oled_write_cmd(0xC8);
    oled_write_cmd(0xDA); oled_write_cmd(0x12);
    oled_write_cmd(0x81); oled_write_cmd(0xCF);
    oled_write_cmd(0xD9); oled_write_cmd(0xF1);
    oled_write_cmd(0xDB); oled_write_cmd(0x40);
    oled_write_cmd(0xA4);
    oled_write_cmd(0xA6);
    oled_write_cmd(0x2E);
    oled_write_cmd(0xAF);
    
    oled_clear();
    return 0;
}

void oled_close(void)
{
    if (oled_fd >= 0) {
        oled_write_cmd(0xAE);
        close(oled_fd);
        oled_fd = -1;
    }
}