#include <stdio.h>

// 计算累加和 1+2+...+n
long long calculate_sum(int n) {
    long long sum = 0;
    for (int i = 1; i <= n; i++) {
        sum += i;
    }
    return sum;
}

// 计算阶乘 n!
long long calculate_factorial(int n) {
    long long factorial = 1;
    for (int i = 1; i <= n; i++) {
        factorial *= i;
    }
    return factorial;
}

int main() {
    int n;
    while(1) {
        printf("请输入一个正整数: ");
        scanf("%d", &n);
        
        if (n <= 0) {
            printf("输入错误，请输入正整数！\n\n");
            continue;
        }
        
        // 计算并输出累加和
        long long sum = calculate_sum(n);
        printf("1到%d的累加和为: %lld\n", n, sum);
        
        // 计算并输出阶乘
        long long factorial = calculate_factorial(n);
        printf("%d的阶乘为: %lld\n\n", n, factorial);
        
    }
    return 0;
}

