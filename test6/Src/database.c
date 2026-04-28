#include "database.h"
#include "esp8266.h"
#include "config.h"
#include <stdio.h>
#include <string.h>
#include <time.h>

int database_send_data(float temp, float humi, int light, int radar_distance, bool radar_motion)
{
    char post_data[256];
    ESP8266Controller *ctrl = esp8266_get_controller();
    
    // 格式：温度,湿度,光照强度,雷达距离(无人=0,有人=距离值)
    int send_distance = radar_motion ? radar_distance : 0;
    
    snprintf(post_data, sizeof(post_data),
             "1,%.2f,%.2f,%d,%d",
             temp, humi, light, send_distance);
    
    return esp8266_send_data(ctrl, post_data);
}