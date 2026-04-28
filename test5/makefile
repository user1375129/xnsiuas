# 交叉编译工具链（根据龙芯开发板调整）
CC = loongarch64-linux-gnu-gcc

# 目录定义
SRC_DIR = Src
INC_DIR = Inc
BUILD_DIR = build

# 编译选项
CFLAGS = -Wall -g -O2 -lm -pthread
CFLAGS += -I$(INC_DIR)  # 添加头文件搜索路径

LDFLAGS = -lm -pthread

# 源文件列表（在Src目录下）
SOURCES = $(SRC_DIR)/main.c \
          $(SRC_DIR)/sht30.c \
          $(SRC_DIR)/light.c \
          $(SRC_DIR)/esp8266.c \
          $(SRC_DIR)/database.c \
          $(SRC_DIR)/gpio.c \
		  $(SRC_DIR)/oled.c \
		  $(SRC_DIR)/radar.c

# 目标文件列表（放在build目录）
OBJECTS = $(addprefix $(BUILD_DIR)/, $(notdir $(SOURCES:.c=.o)))

# 可执行文件名
TARGET = test5

# 默认目标
all: $(BUILD_DIR) $(TARGET)

# 创建build目录
$(BUILD_DIR):
	mkdir -p $(BUILD_DIR)

# 链接生成可执行文件
$(TARGET): $(OBJECTS)
	$(CC) -o $(TARGET) $(OBJECTS) $(LDFLAGS)
	@echo "编译完成: $(TARGET)"

# 编译规则：将Src目录下的.c文件编译成build目录下的.o文件
$(BUILD_DIR)/%.o: $(SRC_DIR)/%.c
	$(CC) $(CFLAGS) -c $< -o $@

# 清理
clean:
	rm -f $(OBJECTS) $(TARGET)
	rm -rf $(BUILD_DIR)
	@echo "清理完成"

# 安装
install: $(TARGET)
	sudo cp $(TARGET) /usr/local/bin/

# 运行
run: $(TARGET)
	sudo ./$(TARGET)

# 调试版本
debug: CFLAGS += -DDEBUG -g
debug: clean all

# 查看文件依赖
depends:
	@echo "源文件: $(SOURCES)"
	@echo "目标文件: $(OBJECTS)"
	@echo "头文件目录: $(INC_DIR)"

.PHONY: all clean install run debug depends