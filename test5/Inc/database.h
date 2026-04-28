#ifndef DATABASE_H
#define DATABASE_H

#include <stdbool.h>

// 发送数据到PC机MySQL数据库
int database_send_data(float temp, float humi, int light, int radar_distance, bool radar_motion);

#endif