#include "light.h"
#include "config.h"
#include <stdio.h>
#include <math.h>

int light_read(int *value)
{
    FILE *fp = fopen(ADC_DEV, "r");
    if (!fp) {
        return -1;
    }
    
    if (fscanf(fp, "%d", value) != 1) {
        fclose(fp);
        return -1;
    }
    
    if (*value < 0 || *value > 4095) {
        fclose(fp);
        return -1;
    }
    
    fclose(fp);
    return 0;
}

int light_adc_to_lux(int adc_value)
{
    if (adc_value <= 0) return 1000;    // 强光 → 1000 lux
    if (adc_value >= 4095) return 0;     // 黑暗 → 0 lux
    
    // 反向映射 + 非线性校准：光照越强→ADC越小→lux越大
    float lux = 1000.0 * pow((4095.0 - adc_value) / 4095.0, 1.2);
    return (int)lux;
}