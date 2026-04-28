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

 Date: 02/04/2026 01:11:34
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for alldata
-- ----------------------------
DROP TABLE IF EXISTS `alldata`;
CREATE TABLE `alldata`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `temp` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL COMMENT '温度',
  `hum` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL COMMENT '湿度',
  `light` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL COMMENT '光照',
  `rd` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL COMMENT '雷达',
  `ip` varchar(20) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL COMMENT 'ip',
  `time` timestamp(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '采集时间',
  `status` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
  `is_compressed` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
  `data_type` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci DEFAULT NULL,
  `original_id` int(0) DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_data_type`(`data_type`) USING BTREE,
  INDEX `idx_is_compressed`(`is_compressed`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5839 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of alldata
-- ----------------------------
INSERT INTO `alldata` VALUES (5570, '19.55', '59.46', '905.36', '95.54', '192.168.79.110', '2026-04-01 20:46:46', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5571, '20.52', '62.47', '949.90', '61.10', '192.168.79.110', '2026-04-01 20:46:54', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5572, '20.87', '63.56', '966.86', '77.61', '192.168.79.110', '2026-04-01 20:47:02', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5573, '21.07', '64.18', '975.61', '86.44', '192.168.79.110', '2026-04-01 20:47:11', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5574, '21.20', '64.56', '981.37', '91.95', '192.168.79.110', '2026-04-01 20:47:19', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5575, '21.28', '64.80', '985.24', '95.66', '192.168.79.110', '2026-04-01 20:47:27', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5576, '21.34', '64.96', '988.51', '98.25', '192.168.79.110', '2026-04-01 20:47:35', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5577, '21.38', '65.07', '990.29', '100.10', '192.168.79.110', '2026-04-01 20:47:43', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5578, '21.41', '65.17', '992.39', '101.44', '192.168.79.110', '2026-04-01 20:47:52', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5579, '21.43', '65.25', '993.09', '102.40', '192.168.79.110', '2026-04-01 20:48:00', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5580, '21.45', '65.33', '993.61', '103.11', '192.168.79.110', '2026-04-01 20:48:08', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5581, '21.47', '65.37', '993.99', '105.51', '192.168.79.110', '2026-04-01 20:48:16', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5582, '23.28', '67.88', '994.80', '107.27', '192.168.79.110', '2026-04-01 20:48:25', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5583, '16.72', '49.26', '995.67', '108.54', '192.168.79.110', '2026-04-01 20:48:33', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5584, '11.93', '35.68', '996.57', '109.48', '192.168.79.110', '2026-04-01 20:48:40', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5585, '8.44', '25.77', '996.41', '110.16', '192.168.79.110', '2026-04-01 20:48:48', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5586, '5.89', '18.54', '997.11', '82.02', '192.168.79.110', '2026-04-01 20:48:55', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5587, '4.03', '13.26', '997.35', '62.02', '192.168.79.110', '2026-04-01 20:49:03', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5588, '2.67', '9.41', '997.26', '49.59', '192.168.79.110', '2026-04-01 20:49:11', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5589, '1.68', '6.60', '997.46', '36.19', '192.168.79.110', '2026-04-01 20:49:18', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5590, '0.95', '4.54', '997.33', '28.58', '192.168.79.110', '2026-04-01 20:49:28', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5591, '0.43', '3.05', '997.51', '26.26', '192.168.79.110', '2026-04-01 20:49:37', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5592, '6.34', '19.28', '997.10', '20.25', '192.168.79.110', '2026-04-01 20:51:48', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5593, '10.64', '31.18', '997.08', '15.86', '192.168.79.110', '2026-04-01 20:51:56', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5594, '13.78', '39.90', '997.06', '15.36', '192.168.79.110', '2026-04-01 20:52:04', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5595, '16.05', '46.28', '996.50', '13.37', '192.168.79.110', '2026-04-01 20:52:13', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5596, '17.69', '50.98', '996.91', '15.16', '192.168.79.110', '2026-04-01 20:52:21', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5597, '18.87', '54.45', '996.93', '15.93', '192.168.79.110', '2026-04-01 20:52:29', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5598, '19.72', '57.06', '997.22', '20.27', '192.168.79.110', '2026-04-01 20:52:37', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5599, '20.32', '59.02', '997.43', '24.25', '192.168.79.110', '2026-04-01 20:52:46', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5600, '22.03', '62.62', '996.77', '22.02', '192.168.79.110', '2026-04-01 20:52:54', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5601, '23.92', '64.74', '996.29', '20.39', '192.168.79.110', '2026-04-01 20:53:02', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5602, '25.44', '66.09', '995.94', '19.21', '192.168.79.110', '2026-04-01 20:53:10', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5603, '26.63', '67.14', '995.69', '16.18', '192.168.79.110', '2026-04-01 20:53:18', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5604, '27.53', '68.03', '996.04', '13.97', '192.168.79.110', '2026-04-01 20:53:27', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5605, '28.20', '68.81', '995.76', '12.36', '192.168.79.110', '2026-04-01 20:53:35', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5606, '28.70', '69.50', '996.37', '11.18', '192.168.79.110', '2026-04-01 20:53:43', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5607, '29.06', '70.13', '996.81', '10.05', '192.168.79.110', '2026-04-01 20:53:52', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5608, '29.19', '68.56', '996.86', '19.76', '192.168.79.110', '2026-04-01 20:54:00', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5609, '29.01', '64.45', '996.36', '17.67', '192.168.79.110', '2026-04-01 20:54:08', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5610, '19.93', '58.62', '907.18', '9.10', '192.168.79.110', '2026-04-01 21:01:40', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5611, '20.92', '61.55', '951.31', '9.55', '192.168.79.110', '2026-04-01 21:01:50', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5612, '21.28', '62.64', '968.11', '10.10', '192.168.79.110', '2026-04-01 21:01:58', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5613, '21.47', '63.24', '977.10', '10.07', '192.168.79.110', '2026-04-01 21:02:09', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5614, '21.60', '63.62', '983.01', '10.64', '192.168.79.110', '2026-04-01 21:02:16', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5615, '21.68', '63.89', '986.70', '9.89', '192.168.79.110', '2026-04-01 21:02:43', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5616, '19.73', '59.61', '906.27', '9.10', '192.168.79.110', '2026-04-01 21:34:55', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5617, '20.70', '62.62', '951.36', '21.11', '192.168.79.110', '2026-04-01 21:35:03', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5618, '21.06', '63.77', '968.89', '21.44', '192.168.79.110', '2026-04-01 21:35:12', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5619, '21.24', '64.39', '978.28', '17.11', '192.168.79.110', '2026-04-01 21:35:20', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5620, '21.36', '64.80', '983.25', '17.37', '192.168.79.110', '2026-04-01 21:35:52', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5621, '21.44', '65.08', '986.87', '18.40', '192.168.79.110', '2026-04-01 21:35:53', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5622, '21.49', '65.28', '989.40', '16.07', '192.168.79.110', '2026-04-01 21:36:55', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5623, '22.01', '65.93', '999.00', '6.00', '192.168.79.110', '2026-04-01 22:16:12', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5624, '22.03', '65.97', '997.00', '6.00', '192.168.79.110', '2026-04-01 22:16:25', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5625, '22.03', '65.95', '995.00', '9.00', '192.168.79.110', '2026-04-01 22:16:27', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5626, '22.04', '65.94', '996.00', '5.00', '192.168.79.110', '2026-04-01 22:16:37', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5627, '24.13', '67.44', '998.00', '5.00', '192.168.79.110', '2026-04-01 22:16:50', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5628, '26.29', '67.41', '995.00', '33.00', '192.168.79.110', '2026-04-01 22:16:53', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5629, '28.13', '71.11', '995.00', '5.00', '192.168.79.110', '2026-04-01 22:17:20', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5630, '22.29', '65.04', '996.00', '7.00', '192.168.79.110', '2026-04-01 22:35:44', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5631, '22.27', '65.13', '997.00', '9.00', '192.168.79.110', '2026-04-01 22:35:52', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5632, '22.25', '65.33', '996.00', '9.00', '192.168.79.110', '2026-04-01 22:36:01', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5633, '22.24', '65.34', '997.00', '11.00', '192.168.79.110', '2026-04-01 22:36:09', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5634, '22.23', '65.47', '997.00', '10.00', '192.168.79.110', '2026-04-01 22:36:17', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5635, '22.22', '65.40', '995.00', '10.00', '192.168.79.110', '2026-04-01 22:36:25', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5636, '22.23', '65.29', '997.00', '8.00', '192.168.79.110', '2026-04-01 22:36:33', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5637, '22.24', '65.09', '999.00', '8.00', '192.168.79.110', '2026-04-01 22:36:42', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5638, '22.25', '64.87', '997.00', '22.00', '192.168.79.110', '2026-04-01 22:36:50', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5639, '22.26', '64.78', '996.00', '22.00', '192.168.79.110', '2026-04-01 22:36:58', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5640, '22.28', '64.89', '998.00', '22.00', '192.168.79.110', '2026-04-01 22:37:07', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5641, '22.28', '64.92', '998.00', '8.00', '192.168.79.110', '2026-04-01 22:37:15', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5642, '22.29', '64.86', '996.00', '16.00', '192.168.79.110', '2026-04-01 22:37:23', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5643, '22.25', '65.16', '998.00', '9.00', '192.168.79.110', '2026-04-01 22:38:03', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5644, '22.23', '65.26', '997.00', '9.00', '192.168.79.110', '2026-04-01 22:38:11', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5645, '22.23', '65.47', '997.00', '32.00', '192.168.79.110', '2026-04-01 22:38:19', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5646, '22.23', '65.47', '995.00', '32.00', '192.168.79.110', '2026-04-01 22:38:28', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5647, '22.24', '65.38', '995.00', '32.00', '192.168.79.110', '2026-04-01 22:38:36', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5648, '22.24', '65.13', '995.00', '11.00', '192.168.79.110', '2026-04-01 22:38:44', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5649, '22.26', '65.02', '998.00', '11.00', '192.168.79.110', '2026-04-01 22:38:52', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5650, '22.29', '65.56', '996.00', '11.00', '192.168.79.110', '2026-04-01 22:39:01', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5651, '22.29', '64.95', '997.00', '9.00', '192.168.79.110', '2026-04-01 22:39:09', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5652, '22.31', '64.72', '997.00', '10.00', '192.168.79.110', '2026-04-01 22:39:17', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5653, '22.31', '64.65', '997.00', '10.00', '192.168.79.110', '2026-04-01 22:39:25', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5654, '23.35', '66.49', '995.00', '18.00', '192.168.79.110', '2026-04-01 22:39:34', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5655, '25.83', '71.47', '995.00', '14.00', '192.168.79.110', '2026-04-01 22:39:42', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5656, '27.86', '72.00', '995.00', '14.00', '192.168.79.110', '2026-04-01 22:39:50', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5657, '29.41', '72.92', '996.00', '8.00', '192.168.79.110', '2026-04-01 22:39:58', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5658, '30.63', '73.68', '998.00', '22.00', '192.168.79.110', '2026-04-01 22:40:07', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5659, '31.56', '74.28', '996.00', '17.00', '192.168.79.110', '2026-04-01 22:40:15', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5660, '32.30', '75.78', '997.00', '17.00', '192.168.79.110', '2026-04-01 22:40:23', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5661, '32.93', '76.24', '997.00', '9.00', '192.168.79.110', '2026-04-01 22:40:31', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5662, '33.45', '76.72', '996.00', '9.00', '192.168.79.110', '2026-04-01 22:40:40', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5663, '33.85', '77.06', '999.00', '9.00', '192.168.79.110', '2026-04-01 22:40:48', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5664, '34.16', '77.47', '995.00', '9.00', '192.168.79.110', '2026-04-01 22:40:56', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5665, '34.19', '68.75', '995.00', '16.00', '192.168.79.110', '2026-04-01 22:41:13', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5666, '33.70', '46.02', '998.00', '14.00', '192.168.79.110', '2026-04-01 22:41:21', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5667, '32.87', '46.02', '997.00', '9.00', '192.168.79.110', '2026-04-01 22:41:29', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5668, '31.89', '48.18', '996.00', '9.00', '192.168.79.110', '2026-04-01 22:41:37', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5669, '30.86', '50.16', '995.00', '19.00', '192.168.79.110', '2026-04-01 22:41:46', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5670, '29.87', '52.16', '995.00', '34.00', '192.168.79.110', '2026-04-01 22:41:54', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5671, '28.97', '53.72', '995.00', '105.00', '192.168.79.110', '2026-04-01 22:42:02', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5672, '28.15', '55.08', '995.00', '10.00', '192.168.79.110', '2026-04-01 22:42:10', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5673, '27.41', '56.45', '997.00', '55.00', '192.168.79.110', '2026-04-01 22:42:19', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5674, '26.74', '57.52', '996.00', '48.00', '192.168.79.110', '2026-04-01 22:42:27', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5675, '26.15', '58.55', '998.00', '95.00', '192.168.79.110', '2026-04-01 22:42:35', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5676, '25.63', '59.42', '996.00', '63.00', '192.168.79.110', '2026-04-01 22:42:43', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5677, '25.19', '60.27', '997.00', '39.00', '192.168.79.110', '2026-04-01 22:42:51', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5678, '22.57', '64.58', '996.00', '6.00', '192.168.79.110', '2026-04-01 22:48:30', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5679, '22.56', '64.55', '995.00', '6.00', '192.168.79.110', '2026-04-01 22:48:39', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5680, '22.55', '64.69', '999.00', '6.00', '192.168.79.110', '2026-04-01 22:48:47', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5681, '26.11', '71.00', '998.00', '19.00', '192.168.79.110', '2026-04-01 22:49:11', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5682, '28.56', '75.84', '995.00', '105.00', '192.168.79.110', '2026-04-01 22:49:36', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5683, '29.59', '50.20', '996.00', '105.00', '192.168.79.110', '2026-04-01 22:50:01', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5684, '29.30', '49.82', '995.00', '8.00', '192.168.79.110', '2026-04-01 22:50:27', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5685, '28.50', '54.47', '995.00', '14.00', '192.168.79.110', '2026-04-01 22:50:52', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5686, '27.57', '57.51', '998.00', '11.00', '192.168.79.110', '2026-04-01 22:51:17', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5687, '26.81', '58.40', '995.00', '8.00', '192.168.79.110', '2026-04-01 22:51:25', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5688, '26.20', '59.09', '998.00', '7.00', '192.168.79.110', '2026-04-01 22:51:33', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5689, '25.70', '59.64', '996.00', '6.00', '192.168.79.110', '2026-04-01 22:51:42', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5690, '25.29', '60.05', '997.00', '6.00', '192.168.79.110', '2026-04-01 22:51:50', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5691, '24.86', '61.28', '998.00', '33.00', '192.168.79.110', '2026-04-01 22:52:15', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5692, '24.45', '62.14', '995.00', '5.00', '192.168.79.110', '2026-04-01 22:52:39', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5693, '24.13', '62.45', '996.00', '6.00', '192.168.79.110', '2026-04-01 22:52:48', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5694, '23.87', '62.62', '997.00', '6.00', '192.168.79.110', '2026-04-01 22:52:56', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5695, '23.66', '62.83', '998.00', '6.00', '192.168.79.110', '2026-04-01 22:53:04', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5696, '23.49', '62.97', '997.00', '6.00', '192.168.79.110', '2026-04-01 22:53:12', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5697, '23.35', '63.21', '998.00', '9.00', '192.168.79.110', '2026-04-01 22:53:21', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5698, '23.24', '63.42', '999.00', '6.00', '192.168.79.110', '2026-04-01 22:53:29', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5699, '23.15', '63.53', '998.00', '6.00', '192.168.79.110', '2026-04-01 22:53:37', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5700, '23.07', '63.60', '995.00', '5.00', '192.168.79.110', '2026-04-01 22:53:45', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5701, '23.01', '63.84', '995.00', '5.00', '192.168.79.110', '2026-04-01 22:53:54', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5702, '22.95', '63.84', '995.00', '14.00', '192.168.79.110', '2026-04-01 22:54:02', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5703, '22.90', '63.94', '995.00', '14.00', '192.168.79.110', '2026-04-01 22:54:10', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5704, '22.86', '64.19', '996.00', '10.00', '192.168.79.110', '2026-04-01 22:54:18', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5705, '22.82', '64.16', '998.00', '10.00', '192.168.79.110', '2026-04-01 22:54:27', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5706, '22.80', '64.14', '994.00', '13.00', '192.168.79.110', '2026-04-01 22:54:35', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5707, '22.78', '64.14', '995.00', '22.00', '192.168.79.110', '2026-04-01 22:54:43', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5708, '22.76', '64.24', '997.00', '9.00', '192.168.79.110', '2026-04-01 22:55:00', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5709, '22.74', '64.21', '998.00', '12.00', '192.168.79.110', '2026-04-01 22:55:08', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5710, '22.72', '64.23', '997.00', '16.00', '192.168.79.110', '2026-04-01 22:55:16', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5711, '22.71', '64.28', '997.00', '11.00', '192.168.79.110', '2026-04-01 22:55:24', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5712, '22.70', '64.31', '997.00', '8.00', '192.168.79.110', '2026-04-01 22:55:33', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5713, '22.68', '64.44', '995.00', '51.00', '192.168.79.110', '2026-04-01 22:55:57', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5714, '22.67', '64.51', '998.00', '12.00', '192.168.79.110', '2026-04-01 22:56:06', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5715, '22.66', '64.46', '995.00', '8.00', '192.168.79.110', '2026-04-01 22:56:14', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5716, '22.65', '64.56', '996.00', '8.00', '192.168.79.110', '2026-04-01 22:56:22', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5717, '22.64', '64.51', '995.00', '8.00', '192.168.79.110', '2026-04-01 22:56:30', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5718, '22.63', '64.42', '995.00', '8.00', '192.168.79.110', '2026-04-01 22:56:39', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5719, '22.62', '64.49', '998.00', '7.00', '192.168.79.110', '2026-04-01 22:56:47', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5720, '22.62', '64.43', '995.00', '6.00', '192.168.79.110', '2026-04-01 22:56:55', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5721, '22.60', '64.45', '996.00', '15.00', '192.168.79.110', '2026-04-01 22:57:03', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5722, '22.62', '64.51', '997.00', '18.00', '192.168.79.110', '2026-04-01 22:57:53', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5723, '22.60', '64.54', '995.00', '9.00', '192.168.79.110', '2026-04-01 22:58:01', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5724, '23.43', '67.34', '996.00', '11.00', '192.168.79.110', '2026-04-01 22:58:09', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5725, '25.74', '53.46', '997.00', '13.00', '192.168.79.110', '2026-04-01 22:58:34', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5726, '26.25', '56.60', '998.00', '8.00', '192.168.79.110', '2026-04-01 22:58:59', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5727, '26.95', '74.12', '996.00', '18.00', '192.168.79.110', '2026-04-01 22:59:23', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5728, '27.24', '62.83', '995.00', '8.00', '192.168.79.110', '2026-04-01 22:59:48', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5729, '27.72', '64.69', '999.00', '11.00', '192.168.79.110', '2026-04-01 23:00:13', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5730, '27.88', '58.41', '999.00', '19.00', '192.168.79.110', '2026-04-01 23:00:38', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5731, '24.01', '62.73', '996.00', '44.00', '192.168.79.110', '2026-04-01 23:03:26', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5732, '23.97', '62.84', '997.00', '8.00', '192.168.79.110', '2026-04-01 23:03:34', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5733, '23.87', '62.81', '998.00', '34.00', '192.168.79.110', '2026-04-01 23:03:59', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5734, '23.78', '62.95', '995.00', '11.00', '192.168.79.110', '2026-04-01 23:04:07', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5735, '23.72', '62.98', '998.00', '22.00', '192.168.79.110', '2026-04-01 23:04:15', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5736, '23.23', '64.03', '998.00', '5.00', '192.168.79.110', '2026-04-01 23:05:43', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5737, '23.22', '63.81', '996.00', '6.00', '192.168.79.110', '2026-04-01 23:05:59', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5738, '23.21', '63.77', '997.00', '5.00', '192.168.79.110', '2026-04-01 23:06:07', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5739, '23.20', '63.67', '995.00', '4.00', '192.168.79.110', '2026-04-01 23:06:32', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5740, '23.19', '63.54', '997.00', '5.00', '192.168.79.110', '2026-04-01 23:06:49', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5741, '23.18', '63.54', '996.00', '5.00', '192.168.79.110', '2026-04-01 23:06:57', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5742, '23.11', '63.68', '996.00', '6.00', '192.168.79.110', '2026-04-01 23:08:03', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5743, '23.09', '63.59', '996.00', '6.00', '192.168.79.110', '2026-04-01 23:08:11', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5744, '23.07', '63.58', '997.00', '6.00', '192.168.79.110', '2026-04-01 23:08:20', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5745, '23.07', '63.64', '998.00', '6.00', '192.168.79.110', '2026-04-01 23:08:28', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5746, '23.06', '63.65', '998.00', '6.00', '192.168.79.110', '2026-04-01 23:08:36', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5747, '23.05', '63.69', '995.00', '26.00', '192.168.79.110', '2026-04-01 23:08:44', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5748, '24.89', '62.34', '997.00', '48.00', '192.168.79.110', '2026-04-01 23:09:09', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5749, '25.79', '55.48', '998.00', '7.00', '192.168.79.110', '2026-04-01 23:09:34', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5750, '26.71', '67.83', '997.00', '2.00', '192.168.79.110', '2026-04-01 23:09:59', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5751, '27.47', '57.35', '996.00', '16.00', '192.168.79.110', '2026-04-01 23:10:23', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5752, '28.03', '57.69', '998.00', '9.00', '192.168.79.110', '2026-04-01 23:10:48', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5753, '28.39', '55.47', '997.00', '25.00', '192.168.79.110', '2026-04-01 23:10:56', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5754, '28.61', '56.09', '997.00', '45.00', '192.168.79.110', '2026-04-01 23:11:05', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5755, '29.23', '73.93', '996.00', '9.00', '192.168.79.110', '2026-04-01 23:11:29', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5756, '29.55', '53.54', '995.00', '14.00', '192.168.79.110', '2026-04-01 23:11:54', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5757, '29.82', '57.53', '995.00', '7.00', '192.168.79.110', '2026-04-01 23:12:19', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5758, '29.94', '54.07', '997.00', '7.00', '192.168.79.110', '2026-04-01 23:12:27', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5759, '29.90', '56.79', '998.00', '42.00', '192.168.79.110', '2026-04-01 23:12:52', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5760, '29.86', '62.39', '995.00', '35.00', '192.168.79.110', '2026-04-01 23:13:00', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5761, '29.81', '64.08', '998.00', '21.00', '192.168.79.110', '2026-04-01 23:13:08', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5762, '29.78', '60.54', '997.00', '21.00', '192.168.79.110', '2026-04-01 23:13:17', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5763, '29.80', '59.80', '996.00', '21.00', '192.168.79.110', '2026-04-01 23:13:25', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5764, '29.82', '59.14', '996.00', '21.00', '192.168.79.110', '2026-04-01 23:13:33', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5765, '29.80', '56.90', '996.00', '21.00', '192.168.79.110', '2026-04-01 23:13:41', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5766, '29.77', '56.77', '997.00', '21.00', '192.168.79.110', '2026-04-01 23:13:50', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5767, '29.75', '56.89', '997.00', '21.00', '192.168.79.110', '2026-04-01 23:13:58', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5768, '29.84', '58.30', '997.00', '21.00', '192.168.79.110', '2026-04-01 23:14:06', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5769, '30.02', '58.79', '998.00', '20.00', '192.168.79.110', '2026-04-01 23:14:14', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5770, '30.16', '57.60', '997.00', '23.00', '192.168.79.110', '2026-04-01 23:14:23', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5771, '30.23', '53.10', '995.00', '8.00', '192.168.79.110', '2026-04-01 23:14:31', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5772, '30.17', '58.81', '996.00', '36.00', '192.168.79.110', '2026-04-01 23:14:56', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5773, '30.10', '58.87', '996.00', '12.00', '192.168.79.110', '2026-04-01 23:15:04', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5774, '30.03', '56.19', '997.00', '6.00', '192.168.79.110', '2026-04-01 23:15:12', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5775, '26.93', '54.60', '996.00', '12.00', '192.168.79.110', '2026-04-01 23:16:22', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5776, '26.38', '59.00', '996.00', '34.00', '192.168.79.110', '2026-04-01 23:16:47', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5777, '26.13', '59.86', '996.00', '19.00', '192.168.79.110', '2026-04-01 23:17:12', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5778, '26.08', '58.72', '995.00', '48.00', '192.168.79.110', '2026-04-01 23:17:37', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5779, '25.96', '59.06', '995.00', '17.00', '192.168.79.110', '2026-04-01 23:17:45', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5780, '25.43', '59.99', '997.00', '105.00', '192.168.79.110', '2026-04-01 23:19:08', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5781, '25.39', '59.12', '998.00', '23.00', '192.168.79.110', '2026-04-01 23:19:33', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5782, '25.39', '59.74', '998.00', '82.00', '192.168.79.110', '2026-04-01 23:19:41', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5783, '25.39', '59.59', '995.00', '18.00', '192.168.79.110', '2026-04-01 23:19:49', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5784, '25.38', '59.31', '996.00', '70.00', '192.168.79.110', '2026-04-01 23:19:58', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5785, '25.36', '59.85', '998.00', '28.00', '192.168.79.110', '2026-04-01 23:20:06', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5786, '26.99', '59.24', '996.00', '45.00', '192.168.79.110', '2026-04-01 23:20:31', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5787, '27.73', '56.78', '998.00', '18.00', '192.168.79.110', '2026-04-01 23:20:57', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5788, '28.22', '59.22', '997.00', '41.00', '192.168.79.110', '2026-04-01 23:21:05', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5789, '28.73', '62.05', '998.00', '31.00', '192.168.79.110', '2026-04-01 23:21:14', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5790, '29.17', '65.85', '996.00', '22.00', '192.168.79.110', '2026-04-01 23:21:22', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5791, '29.51', '68.75', '996.00', '79.00', '192.168.79.110', '2026-04-01 23:21:30', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5792, '28.89', '54.53', '996.00', '11.00', '192.168.79.110', '2026-04-01 23:21:47', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5793, '28.01', '58.65', '996.00', '19.00', '192.168.79.110', '2026-04-01 23:22:11', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5794, '27.34', '59.44', '997.00', '23.00', '192.168.79.110', '2026-04-01 23:22:20', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5795, '26.84', '59.75', '996.00', '20.00', '192.168.79.110', '2026-04-01 23:22:28', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5796, '26.00', '61.69', '996.00', '25.00', '192.168.79.110', '2026-04-01 23:23:55', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5797, '25.36', '61.95', '997.00', '12.00', '192.168.79.110', '2026-04-01 23:24:04', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5798, '24.86', '62.21', '997.00', '13.00', '192.168.79.110', '2026-04-01 23:24:12', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5799, '24.42', '63.22', '996.00', '35.00', '192.168.79.110', '2026-04-01 23:24:37', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5800, '24.08', '63.39', '998.00', '20.00', '192.168.79.110', '2026-04-01 23:24:45', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5801, '23.82', '63.49', '997.00', '43.00', '192.168.79.110', '2026-04-01 23:24:53', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5802, '23.61', '63.67', '995.00', '19.00', '192.168.79.110', '2026-04-01 23:25:01', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5803, '23.43', '64.06', '998.00', '16.00', '192.168.79.110', '2026-04-01 23:25:18', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5804, '23.28', '64.29', '997.00', '13.00', '192.168.79.110', '2026-04-01 23:25:26', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5805, '23.17', '64.54', '998.00', '7.00', '192.168.79.110', '2026-04-01 23:25:43', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5806, '23.08', '64.68', '996.00', '21.00', '192.168.79.110', '2026-04-01 23:25:53', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5807, '23.00', '64.68', '997.00', '12.00', '192.168.79.110', '2026-04-01 23:26:01', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5808, '22.93', '64.72', '995.00', '20.00', '192.168.79.110', '2026-04-01 23:26:09', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5809, '22.87', '64.84', '998.00', '24.00', '192.168.79.110', '2026-04-01 23:26:17', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5810, '23.72', '67.07', '997.00', '23.00', '192.168.79.110', '2026-04-01 23:26:26', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5811, '25.96', '68.16', '995.00', '11.00', '192.168.79.110', '2026-04-01 23:26:50', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5812, '27.45', '60.58', '996.00', '54.00', '192.168.79.110', '2026-04-01 23:27:15', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5813, '28.47', '60.65', '998.00', '54.00', '192.168.79.110', '2026-04-01 23:27:23', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5814, '29.10', '57.29', '998.00', '54.00', '192.168.79.110', '2026-04-01 23:27:31', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5815, '29.48', '56.66', '998.00', '19.00', '192.168.79.110', '2026-04-01 23:27:40', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5816, '30.16', '58.55', '995.00', '20.00', '192.168.79.110', '2026-04-01 23:27:48', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5817, '29.85', '50.83', '995.00', '42.00', '192.168.79.110', '2026-04-01 23:28:04', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5818, '29.32', '51.72', '998.00', '11.00', '192.168.79.110', '2026-04-01 23:28:13', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5819, '28.70', '53.27', '997.00', '11.00', '192.168.79.110', '2026-04-01 23:28:21', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5820, '28.07', '54.66', '995.00', '10.00', '192.168.79.110', '2026-04-01 23:28:29', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5821, '27.45', '55.95', '996.00', '13.00', '192.168.79.110', '2026-04-01 23:28:37', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5822, '26.88', '56.93', '997.00', '16.00', '192.168.79.110', '2026-04-01 23:28:46', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5823, '26.36', '58.02', '997.00', '23.00', '192.168.79.110', '2026-04-01 23:28:54', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5824, '25.90', '59.03', '995.00', '22.00', '192.168.79.110', '2026-04-01 23:29:02', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5825, '27.21', '66.56', '997.00', '9.00', '192.168.79.110', '2026-04-01 23:29:11', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5826, '28.66', '66.24', '997.00', '20.00', '192.168.79.110', '2026-04-01 23:29:19', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5827, '29.82', '67.24', '998.00', '12.00', '192.168.79.110', '2026-04-01 23:29:27', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5828, '30.37', '54.32', '995.00', '11.00', '192.168.79.110', '2026-04-01 23:29:35', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5829, '29.73', '51.98', '996.00', '18.00', '192.168.79.110', '2026-04-01 23:29:52', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5830, '28.94', '54.67', '998.00', '14.00', '192.168.79.110', '2026-04-01 23:30:00', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5831, '28.17', '56.77', '997.00', '9.00', '192.168.79.110', '2026-04-01 23:30:08', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5832, '27.41', '59.13', '998.00', '9.00', '192.168.79.110', '2026-04-01 23:30:25', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5833, '26.84', '60.35', '997.00', '9.00', '192.168.79.110', '2026-04-01 23:30:33', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5834, '26.39', '60.21', '995.00', '27.00', '192.168.79.110', '2026-04-01 23:30:41', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5835, '26.06', '60.33', '996.00', '10.00', '192.168.79.110', '2026-04-01 23:30:50', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5836, '25.81', '60.63', '997.00', '7.00', '192.168.79.110', '2026-04-01 23:30:58', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5837, '25.60', '60.31', '995.00', '12.00', '192.168.79.110', '2026-04-01 23:31:06', 'normal', '0', 'filtered', NULL);
INSERT INTO `alldata` VALUES (5838, '25.43', '60.63', '996.00', '9.00', '192.168.79.110', '2026-04-01 23:31:14', 'normal', '0', 'filtered', NULL);

SET FOREIGN_KEY_CHECKS = 1;
