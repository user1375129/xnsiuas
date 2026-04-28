#include "database.h"
#include "esp8266.h"
#include "config.h"
#include <stdio.h>
#include <string.h>
#include <time.h>

int database_send_data(float temp, float humi, int light)
{
    char post_data[256];
    ESP8266Controller *ctrl = esp8266_get_controller();
    
    snprintf(post_data, sizeof(post_data),
             "1,%.2f,%.2f,%d",
             temp, humi, light);
    
    return esp8266_send_data(ctrl, post_data);
}