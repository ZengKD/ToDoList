/*
 Navicat Premium Data Transfer

 Source Server         : LocalMysql
 Source Server Type    : MySQL
 Source Server Version : 80045 (8.0.45)
 Source Host           : localhost:3306
 Source Schema         : todo_system

 Target Server Type    : MySQL
 Target Server Version : 80045 (8.0.45)
 File Encoding         : 65001

 Date: 29/06/2026 09:21:21
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for 事项内容
-- ----------------------------
DROP TABLE IF EXISTS `事项内容`;
CREATE TABLE `事项内容`  (
  `ID` int NOT NULL AUTO_INCREMENT COMMENT '事项唯一ID',
  `待办内容` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '待办事项详细内容',
  `创建时间` datetime NOT NULL COMMENT '事项创建时间',
  `完成时间` datetime NULL DEFAULT NULL COMMENT '事项完成时间（未完成则为NULL）',
  `分类ID` int NOT NULL COMMENT '事项分类ID，关联字典表ID',
  `用户ID` int NOT NULL COMMENT '所属用户ID，关联用户表ID',
  `重要程度ID` int NOT NULL COMMENT '重要程度ID，关联字典表ID',
  `状态ID` int NOT NULL COMMENT '事项状态ID，关联字典表ID',
  PRIMARY KEY (`ID`) USING BTREE,
  INDEX `idx_user_id`(`用户ID` ASC) USING BTREE,
  INDEX `idx_category_id`(`分类ID` ASC) USING BTREE,
  INDEX `idx_status_id`(`状态ID` ASC) USING BTREE,
  INDEX `idx_importance_id`(`重要程度ID` ASC) USING BTREE,
  CONSTRAINT `fk_todo_category` FOREIGN KEY (`分类ID`) REFERENCES `字典表` (`ID`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_todo_importance` FOREIGN KEY (`重要程度ID`) REFERENCES `字典表` (`ID`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_todo_status` FOREIGN KEY (`状态ID`) REFERENCES `字典表` (`ID`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_todo_user` FOREIGN KEY (`用户ID`) REFERENCES `用户表` (`ID`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '待办事项核心业务表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of 事项内容
-- ----------------------------
INSERT INTO `事项内容` VALUES (1, '完成后端接口开发', '2026-06-01 09:00:00', '2026-06-01 18:00:00', 1, 1, 6, 3);
INSERT INTO `事项内容` VALUES (2, '整理项目文档', '2026-06-02 10:00:00', NULL, 1, 1, 7, 4);
INSERT INTO `事项内容` VALUES (3, '学习SpringBoot3新特性', '2026-06-02 14:00:00', NULL, 2, 2, 7, 5);

-- ----------------------------
-- Table structure for 字典表
-- ----------------------------
DROP TABLE IF EXISTS `字典表`;
CREATE TABLE `字典表`  (
  `ID` int NOT NULL AUTO_INCREMENT COMMENT '字典唯一ID',
  `备注` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '字典枚举值（分类/状态/重要程度等）',
  PRIMARY KEY (`ID`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统数据字典表，存储分类、状态、重要程度等枚举配置' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of 字典表
-- ----------------------------
INSERT INTO `字典表` VALUES (1, '工作');
INSERT INTO `字典表` VALUES (2, '学习');
INSERT INTO `字典表` VALUES (3, '已完成');
INSERT INTO `字典表` VALUES (4, '进行中');
INSERT INTO `字典表` VALUES (5, '未完成');
INSERT INTO `字典表` VALUES (6, '高');
INSERT INTO `字典表` VALUES (7, '中');

-- ----------------------------
-- Table structure for 用户表
-- ----------------------------
DROP TABLE IF EXISTS `用户表`;
CREATE TABLE `用户表`  (
  `ID` int NOT NULL AUTO_INCREMENT COMMENT '用户唯一ID',
  `昵称` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户昵称',
  `登录名` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户登录账号',
  `密码` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户登录密码',
  PRIMARY KEY (`ID`) USING BTREE,
  UNIQUE INDEX `uk_login_name`(`登录名` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统用户信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of 用户表
-- ----------------------------
INSERT INTO `用户表` VALUES (1, '张三', 'zhangsan', '123456');
INSERT INTO `用户表` VALUES (2, '李四', 'lisi', '654321');

SET FOREIGN_KEY_CHECKS = 1;
