#ifndef LIGHT_H
#define LIGHT_H

// 读取光敏传感器ADC值
int light_read(int *value);

// 将ADC值转换为光照强度(lux)
int light_adc_to_lux(int adc_value);

#endif