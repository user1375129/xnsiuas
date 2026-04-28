/*
 Navicat Premium Data Transfer

 Source Server         : MyData
 Source Server Type    : MySQL
 Source Server Version : 80036
 Source Host           : localhost:3306
 Source Schema         : mytest

 Target Server Type    : MySQL
 Target Server Version : 80036
 File Encoding         : 65001

 Date: 02/04/2026 11:42:57
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for datacoll
-- ----------------------------
DROP TABLE IF EXISTS `datacoll`;
CREATE TABLE `datacoll`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '设备IP',
  `temp` decimal(10, 2) DEFAULT NULL COMMENT '温度',
  `hum` decimal(10, 2) DEFAULT NULL COMMENT '湿度',
  `light` decimal(10, 2) DEFAULT NULL COMMENT '光照',
  `rd` decimal(10, 2) DEFAULT NULL COMMENT '雷达',
  `time` datetime(0) NOT NULL COMMENT '采集时间',
  `data_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT 'compressed' COMMENT '数据类型',
  `original_id` bigint(0) DEFAULT NULL COMMENT '原始数据ID',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT 'compressed' COMMENT '状态',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_ip_time`(`ip`, `time`) USING BTREE,
  INDEX `idx_time`(`time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '压缩数据表' ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
