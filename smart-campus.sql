/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80015
 Source Host           : localhost:3306
 Source Schema         : smart-campus

 Target Server Type    : MySQL
 Target Server Version : 80015
 File Encoding         : 65001

 Date: 25/12/2026 21:14:13
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for class_info
-- ----------------------------
DROP TABLE IF EXISTS `class_info`;
CREATE TABLE `class_info`  (
  `class_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '班级ID',
  `class_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '班级编码',
  `class_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '班级名称',
  `major_id` bigint(20) NOT NULL COMMENT '所属专业ID',
  `department_id` bigint(20) NOT NULL COMMENT '所属院系ID（冗余，便于按院系直接筛选）',
  `grade` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '年级，如 2023',
  `head_teacher_id` bigint(20) NULL DEFAULT NULL COMMENT '班主任（sys_user.user_id，角色=教师）',
  `monitor_id` bigint(20) NULL DEFAULT NULL COMMENT '班长（sys_user.user_id，角色=学生）',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1正常 0停用',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`class_id`) USING BTREE,
  UNIQUE INDEX `uk_class_code`(`class_code`) USING BTREE,
  INDEX `idx_class_major`(`major_id`) USING BTREE,
  INDEX `idx_class_department`(`department_id`) USING BTREE,
  INDEX `idx_class_head_teacher`(`head_teacher_id`) USING BTREE,
  CONSTRAINT `fk_class_department` FOREIGN KEY (`department_id`) REFERENCES `department` (`department_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_class_head_teacher` FOREIGN KEY (`head_teacher_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_class_major` FOREIGN KEY (`major_id`) REFERENCES `major` (`major_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '班级表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of class_info
-- ----------------------------
INSERT INTO `class_info` VALUES (1, '001', '22电子商务16班级', 3, 1, '2022', NULL, NULL, 1, '', 1, '2026-11-06 15:58:47', '2026-11-06 16:11:19');
INSERT INTO `class_info` VALUES (2, '002', '22应用日语16班级', 2, 3, '2022', NULL, NULL, 2, '', 1, '2026-11-06 16:03:54', '2026-11-06 16:11:19');
INSERT INTO `class_info` VALUES (3, '003', '22高级1班', 3, 1, '2026', 3, 2, 3, '', 1, '2026-11-20 23:43:08', '2026-11-20 23:43:08');

-- ----------------------------
-- Table structure for course_chapter
-- ----------------------------
DROP TABLE IF EXISTS `course_chapter`;
CREATE TABLE `course_chapter`  (
  `chapter_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '章节ID(UUID)',
  `course_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '所属课程ID（course_info.course_id）',
  `chapter_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '章节名称',
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '章节说明',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '章节排序',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`chapter_id`) USING BTREE,
  INDEX `idx_chapter_course`(`course_id`, `sort_order`) USING BTREE,
  CONSTRAINT `fk_chapter_course` FOREIGN KEY (`course_id`) REFERENCES `course_info` (`course_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课程章节表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of course_chapter
-- ----------------------------
INSERT INTO `course_chapter` VALUES ('0ed1c22e8ba643b6b25d3b2ca29282c8', '0c9396beab3c409da6039438c9650d99', '第二章 Test', 'Test', 2, '2026-11-30 12:32:06', '2026-11-30 12:32:06');
INSERT INTO `course_chapter` VALUES ('1b7caddaece54dbc89270c74cb55243a', '803985cc4c114699b8fab6da32d5aec7', '1.2', '', 1, '2026-12-11 23:24:15', '2026-12-25 20:53:52');
INSERT INTO `course_chapter` VALUES ('1d70b86e1530470ab4bb2ab72b18d87b', '803985cc4c114699b8fab6da32d5aec7', '342', '', 2, '2026-12-25 20:49:16', '2026-12-25 20:53:52');
INSERT INTO `course_chapter` VALUES ('20aa04297a964783b9cbc936dc39002c', '0c9396beab3c409da6039438c9650d99', '第三章', '', 3, '2026-11-30 12:32:06', '2026-11-30 12:32:06');
INSERT INTO `course_chapter` VALUES ('3f4c3bc0707944328331c221031c7676', '0c9396beab3c409da6039438c9650d99', '第一章 Test', '这是一个测试项，测试章节项目', 1, '2026-11-30 12:32:06', '2026-11-30 12:32:06');
INSERT INTO `course_chapter` VALUES ('62f76c48431847c6b9554efa171d52cd', '71f2c4a8c2024558a1868635bf942bf0', '第一章', '', 1, '2026-12-11 23:18:49', '2026-12-12 00:02:48');
INSERT INTO `course_chapter` VALUES ('b00bfa6ff3fa45ee8f68ceadbe1f43e6', '16097b5eb9bf4743be271999eebabb08', '8979', '', 2, '2026-12-25 20:52:45', '2026-12-25 20:52:45');
INSERT INTO `course_chapter` VALUES ('bf9a2c8f03f64c4da0c6077f8d566d29', '16097b5eb9bf4743be271999eebabb08', '1.1', '', 1, '2026-12-25 20:48:09', '2026-12-25 20:52:45');
INSERT INTO `course_chapter` VALUES ('f06092b626a84337aa0ed5e122511da8', '16097b5eb9bf4743be271999eebabb08', '9879', '', 3, '2026-12-25 20:52:45', '2026-12-25 20:52:45');

-- ----------------------------
-- Table structure for course_class
-- ----------------------------
DROP TABLE IF EXISTS `course_class`;
CREATE TABLE `course_class`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `course_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课程ID（course_info.course_id）',
  `class_id` bigint(20) NOT NULL COMMENT '班级ID（class_info.class_id）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_course_class`(`course_id`, `class_id`) USING BTREE,
  INDEX `idx_cc_class`(`class_id`) USING BTREE,
  CONSTRAINT `fk_cc_class` FOREIGN KEY (`class_id`) REFERENCES `class_info` (`class_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_cc_course` FOREIGN KEY (`course_id`) REFERENCES `course_info` (`course_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 37 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课程-班级关联表（课程所属班级）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of course_class
-- ----------------------------
INSERT INTO `course_class` VALUES (27, '71f2c4a8c2024558a1868635bf942bf0', 1, '2026-11-28 23:10:26');
INSERT INTO `course_class` VALUES (28, '71f2c4a8c2024558a1868635bf942bf0', 2, '2026-11-28 23:10:26');
INSERT INTO `course_class` VALUES (30, 'd6d02851a53d4374b41083e0d730ce4b', 3, '2026-11-29 11:43:33');
INSERT INTO `course_class` VALUES (31, '0c9396beab3c409da6039438c9650d99', 1, '2026-11-30 00:49:02');
INSERT INTO `course_class` VALUES (32, '0c9396beab3c409da6039438c9650d99', 2, '2026-11-30 00:49:02');
INSERT INTO `course_class` VALUES (33, '803985cc4c114699b8fab6da32d5aec7', 1, '2026-12-25 20:40:04');
INSERT INTO `course_class` VALUES (34, '803985cc4c114699b8fab6da32d5aec7', 2, '2026-12-25 20:40:04');
INSERT INTO `course_class` VALUES (36, '16097b5eb9bf4743be271999eebabb08', 1, '2026-12-25 20:47:18');

-- ----------------------------
-- Table structure for course_info
-- ----------------------------
DROP TABLE IF EXISTS `course_info`;
CREATE TABLE `course_info`  (
  `course_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课程ID(UUID)',
  `course_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课程名称',
  `course_type` tinyint(4) NOT NULL DEFAULT 1 COMMENT '课程类型：1必修 2选修',
  `teacher_id` bigint(20) NOT NULL COMMENT '授课教师ID（sys_user.user_id，角色=教师）',
  `cover_resource_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程封面图对应的资源ID(resource_info.resource_id)',
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程简介',
  `credit` decimal(3, 1) NOT NULL DEFAULT 0.0 COMMENT '学分',
  `total_hours` int(11) NOT NULL DEFAULT 0 COMMENT '总学时',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
  `record_status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '录制状态：0录制中 1录制完成',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`course_id`) USING BTREE,
  INDEX `idx_course_teacher`(`teacher_id`) USING BTREE,
  INDEX `idx_course_status`(`status`) USING BTREE,
  CONSTRAINT `fk_course_teacher` FOREIGN KEY (`teacher_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课程信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of course_info
-- ----------------------------
INSERT INTO `course_info` VALUES ('0c9396beab3c409da6039438c9650d99', 'Test1', 2, 3, '8b70727ef06344e2af57b867485975a7', 'Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介Test课程简介', 2.0, 32, 1, 1, 1, '2026-11-20 20:10:33', '2026-11-30 12:32:06');
INSERT INTO `course_info` VALUES ('16097b5eb9bf4743be271999eebabb08', '通知测试', 1, 1, '', '', 2.0, 32, 5, 1, 1, '2026-12-25 20:40:34', '2026-12-25 20:52:45');
INSERT INTO `course_info` VALUES ('71f2c4a8c2024558a1868635bf942bf0', 'Test2', 1, 1, '3b3e0a1d30fe4cba9fc5501b42104c2b', '', 2.0, 32, 2, 1, 1, '2026-11-20 20:23:25', '2026-12-12 00:02:48');
INSERT INTO `course_info` VALUES ('803985cc4c114699b8fab6da32d5aec7', 'Test3', 1, 3, '', '', 2.0, 32, 3, 1, 1, '2026-11-20 20:30:10', '2026-12-25 20:53:52');
INSERT INTO `course_info` VALUES ('d6d02851a53d4374b41083e0d730ce4b', 'Test5', 1, 1, '3b3e0a1d30fe4cba9fc5501b42104c2b', '', 2.0, 32, 4, 1, 1, '2026-11-29 11:41:58', '2026-11-29 11:43:33');

-- ----------------------------
-- Table structure for course_lesson
-- ----------------------------
DROP TABLE IF EXISTS `course_lesson`;
CREATE TABLE `course_lesson`  (
  `lesson_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课时ID(UUID)',
  `course_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '所属课程ID（冗余字段，便于按课程直接筛选）',
  `chapter_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '所属章节ID（course_chapter.chapter_id）',
  `lesson_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课时名称',
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课时说明',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '课时排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`lesson_id`) USING BTREE,
  INDEX `idx_lesson_chapter`(`chapter_id`, `sort_order`) USING BTREE,
  INDEX `idx_lesson_course`(`course_id`) USING BTREE,
  CONSTRAINT `fk_lesson_chapter` FOREIGN KEY (`chapter_id`) REFERENCES `course_chapter` (`chapter_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_lesson_course` FOREIGN KEY (`course_id`) REFERENCES `course_info` (`course_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课程课时表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of course_lesson
-- ----------------------------
INSERT INTO `course_lesson` VALUES ('0efbc45ce6044204a2232d80e7552219', '16097b5eb9bf4743be271999eebabb08', 'bf9a2c8f03f64c4da0c6077f8d566d29', '111', '', 1, 1, '2026-12-25 20:48:09', '2026-12-25 20:52:45');
INSERT INTO `course_lesson` VALUES ('23fa484ba76345e08bf76263f001ece6', '0c9396beab3c409da6039438c9650d99', '20aa04297a964783b9cbc936dc39002c', '3.2', '', 2, 1, '2026-11-30 12:32:06', '2026-11-30 12:32:06');
INSERT INTO `course_lesson` VALUES ('394eed719e1d4a61b78523f5c0e7f613', '16097b5eb9bf4743be271999eebabb08', 'b00bfa6ff3fa45ee8f68ceadbe1f43e6', '987', '', 1, 1, '2026-12-25 20:52:45', '2026-12-25 20:52:45');
INSERT INTO `course_lesson` VALUES ('451f826d77804e039de8e551f537f790', '71f2c4a8c2024558a1868635bf942bf0', '62f76c48431847c6b9554efa171d52cd', '1.1', '', 1, 1, '2026-12-11 23:18:49', '2026-12-12 00:02:48');
INSERT INTO `course_lesson` VALUES ('509c851abb0045649ab430f371655222', '0c9396beab3c409da6039438c9650d99', '20aa04297a964783b9cbc936dc39002c', '3.1', '', 1, 1, '2026-11-30 12:32:06', '2026-11-30 12:32:06');
INSERT INTO `course_lesson` VALUES ('53715bc386b34a81904d184632c0487a', '71f2c4a8c2024558a1868635bf942bf0', '62f76c48431847c6b9554efa171d52cd', '1.3', '', 3, 1, '2026-12-11 23:54:30', '2026-12-12 00:02:48');
INSERT INTO `course_lesson` VALUES ('6192e97e5d2b4c5c8b9233b9b78dd5ef', '16097b5eb9bf4743be271999eebabb08', 'f06092b626a84337aa0ed5e122511da8', '98', '', 1, 1, '2026-12-25 20:52:45', '2026-12-25 20:52:45');
INSERT INTO `course_lesson` VALUES ('6204622ebd8b4adba748e5acf328cf37', '803985cc4c114699b8fab6da32d5aec7', '1d70b86e1530470ab4bb2ab72b18d87b', '88', '', 1, 1, '2026-12-25 20:51:27', '2026-12-25 20:53:52');
INSERT INTO `course_lesson` VALUES ('66536774386d4d9da6b48f3191325b6f', '0c9396beab3c409da6039438c9650d99', '0ed1c22e8ba643b6b25d3b2ca29282c8', '1.1第一节', 'Test', 1, 1, '2026-11-30 12:32:06', '2026-11-30 12:32:06');
INSERT INTO `course_lesson` VALUES ('72aebf5d76e94966aa4602068290a39d', '0c9396beab3c409da6039438c9650d99', '3f4c3bc0707944328331c221031c7676', '1.2第二节', 'Test', 2, 1, '2026-11-30 12:32:06', '2026-11-30 12:32:06');
INSERT INTO `course_lesson` VALUES ('b74d2f742fa04b889558adcb106788c7', '0c9396beab3c409da6039438c9650d99', '0ed1c22e8ba643b6b25d3b2ca29282c8', '1.2第二节', 'Test', 2, 1, '2026-11-30 12:32:06', '2026-11-30 12:32:06');
INSERT INTO `course_lesson` VALUES ('c6898517f2304add9e3c4adef3654194', '803985cc4c114699b8fab6da32d5aec7', '1b7caddaece54dbc89270c74cb55243a', '234', '', 1, 1, '2026-12-25 20:49:16', '2026-12-25 20:53:52');
INSERT INTO `course_lesson` VALUES ('d497b8a6d2884d0f88920bc39f2af923', '0c9396beab3c409da6039438c9650d99', '3f4c3bc0707944328331c221031c7676', '1.1第一节', 'TestTestTestTestTestTest\nTestTestTestTestTestTest\nTestTest', 1, 1, '2026-11-30 12:32:06', '2026-11-30 12:32:06');
INSERT INTO `course_lesson` VALUES ('dac4a948a2504db58c4ef89a2724b5f5', '71f2c4a8c2024558a1868635bf942bf0', '62f76c48431847c6b9554efa171d52cd', '1.2', '', 2, 1, '2026-12-11 23:53:52', '2026-12-12 00:02:48');
INSERT INTO `course_lesson` VALUES ('f15faa34d5b44fa49e5e29270e0c96b7', '71f2c4a8c2024558a1868635bf942bf0', '62f76c48431847c6b9554efa171d52cd', '1.4', '', 4, 1, '2026-12-12 00:02:48', '2026-12-12 00:02:48');

-- ----------------------------
-- Table structure for course_resource
-- ----------------------------
DROP TABLE IF EXISTS `course_resource`;
CREATE TABLE `course_resource`  (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键(UUID)',
  `course_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课程ID（course_info.course_id）',
  `lesson_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所属课时ID；NULL表示课程级资源',
  `resource_type` tinyint(4) NOT NULL COMMENT '资源类型：1视频 2课件 3课后习题',
  `is_primary` tinyint(4) NULL DEFAULT 0 COMMENT '是否是主资源1:是 0:不是',
  `resource_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '资源ID：视频/课件=resource_info.resource_id，课后习题=paper_info.paper_id',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '资源排序',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_cr_course`(`course_id`) USING BTREE,
  INDEX `idx_cr_lesson`(`lesson_id`) USING BTREE,
  INDEX `idx_cr_type`(`resource_type`) USING BTREE,
  INDEX `idx_cr_resource`(`resource_id`) USING BTREE,
  CONSTRAINT `fk_cr_course` FOREIGN KEY (`course_id`) REFERENCES `course_info` (`course_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_cr_lesson` FOREIGN KEY (`lesson_id`) REFERENCES `course_lesson` (`lesson_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课程资源关联表（视频/课件/课后习题）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of course_resource
-- ----------------------------
INSERT INTO `course_resource` VALUES ('0943d80339c448c095247856f613eac5', '0c9396beab3c409da6039438c9650d99', '72aebf5d76e94966aa4602068290a39d', 2, 1, '8b70727ef06344e2af57b867485975a7', 1, '2026-11-30 12:32:06');
INSERT INTO `course_resource` VALUES ('152655cf3539495ca26bfe35b5792788', '0c9396beab3c409da6039438c9650d99', '23fa484ba76345e08bf76263f001ece6', 2, 1, '700fec14d9f84c8fa5ea4756ce19b574', 1, '2026-11-30 12:32:06');
INSERT INTO `course_resource` VALUES ('1968d87a2d7448bc8dc6495aa5a22530', '0c9396beab3c409da6039438c9650d99', 'b74d2f742fa04b889558adcb106788c7', 1, 1, '8bc6e15907e34ffe81da6619bb807097', 1, '2026-11-30 12:32:06');
INSERT INTO `course_resource` VALUES ('1e68b7e8165b4c4c862fc07863034253', '71f2c4a8c2024558a1868635bf942bf0', 'dac4a948a2504db58c4ef89a2724b5f5', 1, 1, 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-12 00:02:48');
INSERT INTO `course_resource` VALUES ('2184104523234b3793d149d532525678', '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', 3, 0, '12d19d135a154f018c804a3f24beddf1', 1, '2026-11-30 12:32:06');
INSERT INTO `course_resource` VALUES ('285701a177b14b33ba20d2eca2e57625', '0c9396beab3c409da6039438c9650d99', '66536774386d4d9da6b48f3191325b6f', 1, 1, '8bc6e15907e34ffe81da6619bb807097', 1, '2026-11-30 12:32:06');
INSERT INTO `course_resource` VALUES ('29023df962aa4685bcf3f5c2ed848f89', '0c9396beab3c409da6039438c9650d99', '72aebf5d76e94966aa4602068290a39d', 3, 0, '12d19d135a154f018c804a3f24beddf1', 1, '2026-11-30 12:32:06');
INSERT INTO `course_resource` VALUES ('2f9f79e8d81746dab48e51891ec79d64', '71f2c4a8c2024558a1868635bf942bf0', 'f15faa34d5b44fa49e5e29270e0c96b7', 1, 1, 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-12 00:02:48');
INSERT INTO `course_resource` VALUES ('3aaa09bbef28490c9a8f486b3cf7682d', '0c9396beab3c409da6039438c9650d99', '72aebf5d76e94966aa4602068290a39d', 1, 1, 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-11-30 12:32:06');
INSERT INTO `course_resource` VALUES ('3c98cf43a0974f38a7213f671de484d8', '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', 1, 1, '8bc6e15907e34ffe81da6619bb807097', 1, '2026-11-30 12:32:06');
INSERT INTO `course_resource` VALUES ('4b5e65d90b3d47a58980a8a6c7f883a2', '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', 3, 0, 'paper_java_basic_001', 2, '2026-11-30 12:32:06');
INSERT INTO `course_resource` VALUES ('50cd53f9c85e4f82a65e4507bd924aa8', '16097b5eb9bf4743be271999eebabb08', '394eed719e1d4a61b78523f5c0e7f613', 1, 1, '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-25 20:52:45');
INSERT INTO `course_resource` VALUES ('62889ed63c534faca229d3665bc78df4', '0c9396beab3c409da6039438c9650d99', '509c851abb0045649ab430f371655222', 2, 1, '976251b36be34550a45fcffb9ce50300', 1, '2026-11-30 12:32:06');
INSERT INTO `course_resource` VALUES ('73fceda68a9746aa8e34ca8f6aa0ccf1', '803985cc4c114699b8fab6da32d5aec7', '6204622ebd8b4adba748e5acf328cf37', 1, 1, 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-25 20:53:52');
INSERT INTO `course_resource` VALUES ('82b4a126cd424986b3b2155190e6b8e6', '16097b5eb9bf4743be271999eebabb08', '6192e97e5d2b4c5c8b9233b9b78dd5ef', 1, 1, 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-25 20:52:45');
INSERT INTO `course_resource` VALUES ('8706cedb3cf14429bd8a683490d6cd89', '0c9396beab3c409da6039438c9650d99', '66536774386d4d9da6b48f3191325b6f', 2, 1, '8b70727ef06344e2af57b867485975a7', 1, '2026-11-30 12:32:06');
INSERT INTO `course_resource` VALUES ('8984efb8f032410d9519c0453410092d', '71f2c4a8c2024558a1868635bf942bf0', '451f826d77804e039de8e551f537f790', 1, 1, 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-12 00:02:48');
INSERT INTO `course_resource` VALUES ('8a3049343d65426db73bae80b76a0a6c', '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', 2, 1, '8b70727ef06344e2af57b867485975a7', 1, '2026-11-30 12:32:06');
INSERT INTO `course_resource` VALUES ('8c78a8fb27da4b15975aa5f39a5cdbe7', '16097b5eb9bf4743be271999eebabb08', '0efbc45ce6044204a2232d80e7552219', 1, 1, 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-25 20:52:45');
INSERT INTO `course_resource` VALUES ('a2b7d47c488b44699a2e2f7f879f0e75', '71f2c4a8c2024558a1868635bf942bf0', '53715bc386b34a81904d184632c0487a', 1, 1, 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-12 00:02:48');
INSERT INTO `course_resource` VALUES ('c8c6a7595fe1496c8b6e3870b9898c58', '803985cc4c114699b8fab6da32d5aec7', 'c6898517f2304add9e3c4adef3654194', 3, 0, '12d19d135a154f018c804a3f24beddf1', 1, '2026-12-25 20:53:52');
INSERT INTO `course_resource` VALUES ('ff6279cccc8b475f9237593ef36edd7f', '803985cc4c114699b8fab6da32d5aec7', 'c6898517f2304add9e3c4adef3654194', 1, 1, '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-25 20:53:52');

-- ----------------------------
-- Table structure for department
-- ----------------------------
DROP TABLE IF EXISTS `department`;
CREATE TABLE `department`  (
  `department_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '院系ID',
  `department_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '院系编码',
  `department_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '院系名称',
  `manager` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '负责人',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1正常 0停用',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`department_id`) USING BTREE,
  UNIQUE INDEX `uk_department_code`(`department_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '院系表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of department
-- ----------------------------
INSERT INTO `department` VALUES (1, '001', '电子商务', '冯月', 2, '没用的学院', 1, '2026-09-02 18:49:07', '2026-11-06 16:04:08');
INSERT INTO `department` VALUES (3, '003', '日语学院', '吉吉', 1, '发', 1, '2026-09-02 19:03:15', '2026-11-06 16:04:08');

-- ----------------------------
-- Table structure for exam_class
-- ----------------------------
DROP TABLE IF EXISTS `exam_class`;
CREATE TABLE `exam_class`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `exam_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '考试ID（exam_info.exam_id）',
  `class_id` bigint(20) NOT NULL COMMENT '班级ID（class_info.class_id）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_exam_class`(`exam_id`, `class_id`) USING BTREE,
  INDEX `idx_ec_class`(`class_id`) USING BTREE,
  CONSTRAINT `fk_ec_class` FOREIGN KEY (`class_id`) REFERENCES `class_info` (`class_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_ec_exam` FOREIGN KEY (`exam_id`) REFERENCES `exam_info` (`exam_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 32 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '考试-班级关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of exam_class
-- ----------------------------
INSERT INTO `exam_class` VALUES (8, '34962cb84f9d45789a3e4b7809f2a242', 1, '2026-11-20 23:43:18');
INSERT INTO `exam_class` VALUES (9, '34962cb84f9d45789a3e4b7809f2a242', 2, '2026-11-20 23:43:18');
INSERT INTO `exam_class` VALUES (10, '34962cb84f9d45789a3e4b7809f2a242', 3, '2026-11-20 23:43:18');
INSERT INTO `exam_class` VALUES (25, '7cef707ce9394c8aa74a4c85cc956c92', 1, '2026-12-14 00:21:24');
INSERT INTO `exam_class` VALUES (26, '7cef707ce9394c8aa74a4c85cc956c92', 2, '2026-12-14 00:21:24');
INSERT INTO `exam_class` VALUES (27, 'fb66ebbda89943f9a91ed0375886a93f', 1, '2026-12-19 01:17:34');
INSERT INTO `exam_class` VALUES (28, 'fb66ebbda89943f9a91ed0375886a93f', 2, '2026-12-19 01:17:34');
INSERT INTO `exam_class` VALUES (29, 'fb66ebbda89943f9a91ed0375886a93f', 3, '2026-12-19 01:17:34');
INSERT INTO `exam_class` VALUES (30, 'aa0f3ea1572c415e904833282d30c4fb', 1, '2026-12-25 20:37:01');
INSERT INTO `exam_class` VALUES (31, '00b97559bfd34c51a8d2e5c7fae34f47', 1, '2026-12-25 20:37:40');

-- ----------------------------
-- Table structure for exam_info
-- ----------------------------
DROP TABLE IF EXISTS `exam_info`;
CREATE TABLE `exam_info`  (
  `exam_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '考试ID（UUID）',
  `exam_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '考试名称',
  `course_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所属课程ID（course_info.course_id，为空表示跨课程统考）',
  `paper_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '考试试卷ID（paper_info.paper_id，paper_type=2）',
  `creator_id` bigint(20) NOT NULL COMMENT '创建人ID（sys_user.user_id）',
  `start_time` datetime(0) NOT NULL COMMENT '开考时间',
  `end_time` datetime(0) NOT NULL COMMENT '截止时间（须晚于开考时间）',
  `duration` int(11) NOT NULL DEFAULT 0 COMMENT '考试时长（分钟，0表示不限时）',
  `pass_score` decimal(6, 2) NOT NULL DEFAULT 0.00 COMMENT '及格分（0表示不设）',
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '考试说明',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`exam_id`) USING BTREE,
  INDEX `idx_exam_paper`(`paper_id`) USING BTREE,
  INDEX `idx_exam_course`(`course_id`) USING BTREE,
  INDEX `idx_exam_creator`(`creator_id`) USING BTREE,
  INDEX `idx_exam_time`(`start_time`, `end_time`) USING BTREE,
  INDEX `idx_exam_status`(`status`) USING BTREE,
  CONSTRAINT `fk_exam_course` FOREIGN KEY (`course_id`) REFERENCES `course_info` (`course_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_exam_creator` FOREIGN KEY (`creator_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_exam_paper` FOREIGN KEY (`paper_id`) REFERENCES `paper_info` (`paper_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '考试信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of exam_info
-- ----------------------------
INSERT INTO `exam_info` VALUES ('00b97559bfd34c51a8d2e5c7fae34f47', '考试通知2', '0c9396beab3c409da6039438c9650d99', '197aab4dde2e440e870b3db82f81c4ec', 1, '2026-12-27 00:00:00', '2026-12-28 00:00:00', 120, 60.00, '', 1, '2026-12-25 20:37:40', '2026-12-25 20:37:40');
INSERT INTO `exam_info` VALUES ('34962cb84f9d45789a3e4b7809f2a242', '期末考试', '0c9396beab3c409da6039438c9650d99', '197aab4dde2e440e870b3db82f81c4ec', 3, '2026-11-20 00:00:00', '2026-11-21 00:00:00', 120, 60.00, '', 1, '2026-11-20 23:17:42', '2026-11-20 23:43:18');
INSERT INTO `exam_info` VALUES ('7cef707ce9394c8aa74a4c85cc956c92', '期中考试', '71f2c4a8c2024558a1868635bf942bf0', '197aab4dde2e440e870b3db82f81c4ec', 3, '2026-12-11 23:44:28', '2026-12-19 23:44:30', 120, 60.00, '', 1, '2026-11-20 23:44:31', '2026-12-14 00:21:24');
INSERT INTO `exam_info` VALUES ('aa0f3ea1572c415e904833282d30c4fb', '测试通知', '0c9396beab3c409da6039438c9650d99', '197aab4dde2e440e870b3db82f81c4ec', 1, '2026-12-25 00:00:00', '2026-12-26 00:00:00', 120, 60.00, '', 1, '2026-12-25 20:37:01', '2026-12-25 20:37:01');
INSERT INTO `exam_info` VALUES ('fb66ebbda89943f9a91ed0375886a93f', '444', '0c9396beab3c409da6039438c9650d99', '197aab4dde2e440e870b3db82f81c4ec', 1, '2026-12-18 00:00:00', '2026-12-20 00:00:00', 120, 60.00, '', 1, '2026-12-19 01:17:34', '2026-12-19 01:17:34');

-- ----------------------------
-- Table structure for major
-- ----------------------------
DROP TABLE IF EXISTS `major`;
CREATE TABLE `major`  (
  `major_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '专业ID',
  `major_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '专业编码',
  `major_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '专业名称',
  `department_id` bigint(20) NOT NULL COMMENT '所属院系ID',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1正常 0停用',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`major_id`) USING BTREE,
  UNIQUE INDEX `uk_major_code`(`major_code`) USING BTREE,
  INDEX `idx_major_department`(`department_id`) USING BTREE,
  CONSTRAINT `fk_major_department` FOREIGN KEY (`department_id`) REFERENCES `department` (`department_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '专业表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of major
-- ----------------------------
INSERT INTO `major` VALUES (2, '002', '日语专业', 3, 2, '好专业', 1, '2026-09-14 23:48:11', '2026-09-14 23:48:15');
INSERT INTO `major` VALUES (3, '001', '软件技术', 1, 2, '', 1, '2026-09-14 23:48:37', '2026-09-14 23:48:37');

-- ----------------------------
-- Table structure for message_info
-- ----------------------------
DROP TABLE IF EXISTS `message_info`;
CREATE TABLE `message_info`  (
  `message_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '消息ID（UUID）',
  `message_type` tinyint(4) NOT NULL COMMENT '消息类型：1课程通知 2考试安排 3课后习题批阅 4考试批阅 5公告消息',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '消息标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '消息内容（业务消息为纯文本摘要，公告消息为富文本快照）',
  `biz_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联业务ID，含义随 message_type：1=课程ID(course_info.course_id) 2=考试ID(exam_info.exam_id) 3/4=提交ID(paper_submit.submit_id) 5=公告ID(sys_notice.notice_id)',
  `course_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联课程ID（course_info.course_id，用于消息详情跳转；公告消息/跨课程统考可为空）',
  `sender_id` bigint(20) NULL DEFAULT NULL COMMENT '发送人ID（sys_user.user_id：课程通知/考试为授课教师，批阅消息为批阅教师，公告为发布人）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '消息产生时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`message_id`) USING BTREE,
  INDEX `idx_message_type_time`(`message_type`, `create_time`) USING BTREE,
  INDEX `idx_message_biz`(`biz_id`) USING BTREE,
  INDEX `idx_message_course`(`course_id`) USING BTREE,
  INDEX `idx_message_sender`(`sender_id`) USING BTREE,
  CONSTRAINT `fk_message_sender` FOREIGN KEY (`sender_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '消息内容表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of message_info
-- ----------------------------
INSERT INTO `message_info` VALUES ('266edecce4e94d6891b5c3c51f2a114b', 2, '考试安排：考试通知2', '考试《考试通知2》（所属课程：Test1）将于 2026-12-27 00:00:00 开考，2026-12-28 00:00:00 截止，考试时长 120 分钟，请提前做好准备。', '00b97559bfd34c51a8d2e5c7fae34f47', '0c9396beab3c409da6039438c9650d99', 1, '2026-12-25 20:37:40', '2026-12-25 20:37:40');
INSERT INTO `message_info` VALUES ('43c432a6e5b541b7aa9bb86ac48b85f1', 4, '考试成绩已发布：测试通知', '你的考试《测试通知》已批阅完成，最终得分 17.5 分（及格线 60 分），未通过，点击查看批阅详情。', 'e071adea2c744afaaa507724059aba4d', '0c9396beab3c409da6039438c9650d99', 1, '2026-12-25 20:39:13', '2026-12-25 20:39:13');
INSERT INTO `message_info` VALUES ('583cb0cd19b340ceb05a37c48bf59cdd', 2, '考试安排：测试通知', '考试《测试通知》（所属课程：Test1）将于 2026-12-25 00:00:00 开考，2026-12-26 00:00:00 截止，考试时长 120 分钟，请提前做好准备。', 'aa0f3ea1572c415e904833282d30c4fb', '0c9396beab3c409da6039438c9650d99', 1, '2026-12-25 20:37:01', '2026-12-25 20:37:01');
INSERT INTO `message_info` VALUES ('5bc6fa2032c04b91bc98893ea4f4862b', 1, '课程内容更新：Test3', '课程《Test3》的课程内容已更新（共 2 个章节、1 个课时），点击查看最新课程内容。', '803985cc4c114699b8fab6da32d5aec7', '803985cc4c114699b8fab6da32d5aec7', 3, '2026-12-25 20:49:16', '2026-12-25 20:49:16');
INSERT INTO `message_info` VALUES ('6c6389006870452b80244ec363f84760', 1, '课程内容更新：通知测试', '课程《通知测试》的课程内容已更新（共 3 个章节、3 个课时），点击查看最新课程内容。', '16097b5eb9bf4743be271999eebabb08', '16097b5eb9bf4743be271999eebabb08', 1, '2026-12-25 20:52:45', '2026-12-25 20:52:45');
INSERT INTO `message_info` VALUES ('7c9ac11b521e4a8490c770a7cecb78fd', 5, '测试', '测试', '9cf3f24f53824167afbf1370a2198725', NULL, 3, '2026-12-25 20:35:00', '2026-12-25 20:35:00');
INSERT INTO `message_info` VALUES ('91b37697496a4dc18282552238e3b7d3', 1, '课程内容更新：Test3', '课程《Test3》的课程内容已更新（共 2 个章节、2 个课时），点击查看最新课程内容。', '803985cc4c114699b8fab6da32d5aec7', '803985cc4c114699b8fab6da32d5aec7', 3, '2026-12-25 20:53:52', '2026-12-25 20:53:52');
INSERT INTO `message_info` VALUES ('91c0c8c68a584a5787e87846ad94d491', 1, '新课程上线：通知测试', '课程《通知测试》已开放学习，点击查看课程详情。', '16097b5eb9bf4743be271999eebabb08', '16097b5eb9bf4743be271999eebabb08', 1, '2026-12-25 20:40:34', '2026-12-25 20:40:34');
INSERT INTO `message_info` VALUES ('92c3fa75278a4acbbbb141be36610ff0', 1, '课程内容更新：Test3', '课程《Test3》的课程内容已更新（共 2 个章节、2 个课时），点击查看最新课程内容。', '803985cc4c114699b8fab6da32d5aec7', '803985cc4c114699b8fab6da32d5aec7', 3, '2026-12-25 20:51:27', '2026-12-25 20:51:27');
INSERT INTO `message_info` VALUES ('cb60b90a9f674669839d12a6e254a352', 1, '课程内容更新：通知测试', '课程《通知测试》的课程内容已更新（共 1 个章节、1 个课时），点击查看最新课程内容。', '16097b5eb9bf4743be271999eebabb08', '16097b5eb9bf4743be271999eebabb08', 1, '2026-12-25 20:48:09', '2026-12-25 20:48:09');
INSERT INTO `message_info` VALUES ('f752d77a1be74ca5b037388a8666bcf2', 3, '课后习题批阅完成：11', '你的课后习题《11》已批阅完成，最终得分 2.5 分（及格线 0 分），已通过，点击查看批阅详情。', 'f376cc3601644abeafc3d47ad114ef02', '803985cc4c114699b8fab6da32d5aec7', 1, '2026-12-25 20:54:40', '2026-12-25 20:54:40');

-- ----------------------------
-- Table structure for message_receive
-- ----------------------------
DROP TABLE IF EXISTS `message_receive`;
CREATE TABLE `message_receive`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `message_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '消息ID（message_info.message_id）',
  `receiver_id` bigint(20) NOT NULL COMMENT '接收人ID（sys_user.user_id，学生）',
  `message_type` tinyint(4) NOT NULL COMMENT '消息类型冗余（1课程通知 2考试安排 3课后习题批阅 4考试批阅 5公告消息），列表按类型筛选免回表',
  `read_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '阅读状态：0未读 1已读',
  `read_time` datetime(0) NULL DEFAULT NULL COMMENT '阅读时间',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '接收时间（列表排序字段）',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_message_receive`(`message_id`, `receiver_id`) USING BTREE,
  INDEX `idx_receive_receiver_time`(`receiver_id`, `create_time`) USING BTREE,
  INDEX `idx_receive_receiver_type`(`receiver_id`, `message_type`, `create_time`) USING BTREE,
  INDEX `idx_receive_unread`(`receiver_id`, `read_status`, `message_type`) USING BTREE,
  CONSTRAINT `fk_receive_message` FOREIGN KEY (`message_id`) REFERENCES `message_info` (`message_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '消息接收表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of message_receive
-- ----------------------------
INSERT INTO `message_receive` VALUES (1, '7c9ac11b521e4a8490c770a7cecb78fd', 2, 5, 1, '2026-12-25 20:35:05', '2026-12-25 20:35:00', '2026-12-25 20:35:05');
INSERT INTO `message_receive` VALUES (2, '7c9ac11b521e4a8490c770a7cecb78fd', 6, 5, 0, NULL, '2026-12-25 20:35:00', '2026-12-25 20:35:00');
INSERT INTO `message_receive` VALUES (3, '583cb0cd19b340ceb05a37c48bf59cdd', 2, 2, 1, '2026-12-25 20:37:15', '2026-12-25 20:37:01', '2026-12-25 20:37:15');
INSERT INTO `message_receive` VALUES (4, '583cb0cd19b340ceb05a37c48bf59cdd', 6, 2, 0, NULL, '2026-12-25 20:37:01', '2026-12-25 20:37:01');
INSERT INTO `message_receive` VALUES (5, '266edecce4e94d6891b5c3c51f2a114b', 2, 2, 1, '2026-12-25 20:37:54', '2026-12-25 20:37:40', '2026-12-25 20:37:54');
INSERT INTO `message_receive` VALUES (6, '266edecce4e94d6891b5c3c51f2a114b', 6, 2, 0, NULL, '2026-12-25 20:37:40', '2026-12-25 20:37:40');
INSERT INTO `message_receive` VALUES (7, '43c432a6e5b541b7aa9bb86ac48b85f1', 2, 4, 1, '2026-12-25 20:39:30', '2026-12-25 20:39:13', '2026-12-25 20:39:30');
INSERT INTO `message_receive` VALUES (8, '91c0c8c68a584a5787e87846ad94d491', 2, 1, 1, '2026-12-25 20:40:48', '2026-12-25 20:40:34', '2026-12-25 20:40:48');
INSERT INTO `message_receive` VALUES (9, '91c0c8c68a584a5787e87846ad94d491', 6, 1, 0, NULL, '2026-12-25 20:40:34', '2026-12-25 20:40:34');
INSERT INTO `message_receive` VALUES (10, 'cb60b90a9f674669839d12a6e254a352', 2, 1, 1, '2026-12-25 20:48:20', '2026-12-25 20:48:09', '2026-12-25 20:48:20');
INSERT INTO `message_receive` VALUES (11, 'cb60b90a9f674669839d12a6e254a352', 6, 1, 0, NULL, '2026-12-25 20:48:09', '2026-12-25 20:48:09');
INSERT INTO `message_receive` VALUES (12, '5bc6fa2032c04b91bc98893ea4f4862b', 2, 1, 1, '2026-12-25 20:49:22', '2026-12-25 20:49:16', '2026-12-25 20:49:22');
INSERT INTO `message_receive` VALUES (13, '5bc6fa2032c04b91bc98893ea4f4862b', 6, 1, 0, NULL, '2026-12-25 20:49:16', '2026-12-25 20:49:16');
INSERT INTO `message_receive` VALUES (14, '92c3fa75278a4acbbbb141be36610ff0', 2, 1, 1, '2026-12-25 20:52:01', '2026-12-25 20:51:27', '2026-12-25 20:52:01');
INSERT INTO `message_receive` VALUES (15, '92c3fa75278a4acbbbb141be36610ff0', 6, 1, 0, NULL, '2026-12-25 20:51:27', '2026-12-25 20:51:27');
INSERT INTO `message_receive` VALUES (16, '6c6389006870452b80244ec363f84760', 2, 1, 1, '2026-12-25 20:52:52', '2026-12-25 20:52:45', '2026-12-25 20:52:52');
INSERT INTO `message_receive` VALUES (17, '6c6389006870452b80244ec363f84760', 6, 1, 0, NULL, '2026-12-25 20:52:45', '2026-12-25 20:52:45');
INSERT INTO `message_receive` VALUES (18, '91b37697496a4dc18282552238e3b7d3', 2, 1, 1, '2026-12-25 20:54:00', '2026-12-25 20:53:52', '2026-12-25 20:54:00');
INSERT INTO `message_receive` VALUES (19, '91b37697496a4dc18282552238e3b7d3', 6, 1, 0, NULL, '2026-12-25 20:53:52', '2026-12-25 20:53:52');
INSERT INTO `message_receive` VALUES (20, 'f752d77a1be74ca5b037388a8666bcf2', 2, 3, 1, '2026-12-25 20:54:49', '2026-12-25 20:54:40', '2026-12-25 20:54:49');

-- ----------------------------
-- Table structure for paper_info
-- ----------------------------
DROP TABLE IF EXISTS `paper_info`;
CREATE TABLE `paper_info`  (
  `paper_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '试卷ID（UUID）',
  `paper_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '试卷名称',
  `paper_type` tinyint(4) NOT NULL COMMENT '试卷类型：1课后习题 2考试试卷',
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '试卷说明/做题要求',
  `total_score` decimal(6, 2) NOT NULL DEFAULT 0.00 COMMENT '试卷总分（卷内题目分值合计）',
  `question_count` int(11) NOT NULL DEFAULT 0 COMMENT '题目数量（冗余统计，保存时重算）',
  `duration` int(11) NOT NULL DEFAULT 0 COMMENT '考试时长（分钟，0表示不限时；课后习题一般为0）',
  `pass_score` decimal(6, 2) NOT NULL DEFAULT 0.00 COMMENT '及格分（考试试卷使用，0表示不设）',
  `creator_id` bigint(20) NOT NULL COMMENT '创建人ID（sys_user.user_id）',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1正常 0停用',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`paper_id`) USING BTREE,
  INDEX `idx_paper_type`(`paper_type`) USING BTREE,
  INDEX `idx_paper_creator`(`creator_id`) USING BTREE,
  CONSTRAINT `fk_paper_creator` FOREIGN KEY (`creator_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '试卷信息表（课后习题/考试试卷）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of paper_info
-- ----------------------------
INSERT INTO `paper_info` VALUES ('12d19d135a154f018c804a3f24beddf1', '11', 1, '', 75.00, 10, 0, 0.00, 3, 1, '2026-11-20 17:50:56', '2026-11-20 17:50:56');
INSERT INTO `paper_info` VALUES ('197aab4dde2e440e870b3db82f81c4ec', '持久性测试', 2, '自由发挥', 125.00, 20, 120, 60.00, 3, 1, '2026-11-20 23:17:03', '2026-11-20 23:17:03');
INSERT INTO `paper_info` VALUES ('paper_java_basic_001', 'Java 基础精简练习', 1, 'Java 基础、集合、并发、异常等知识点，共 20 题。', 125.00, 20, 0, 0.00, 1, 1, '2026-11-18 21:30:47', '2026-11-19 21:34:46');

-- ----------------------------
-- Table structure for paper_question
-- ----------------------------
DROP TABLE IF EXISTS `paper_question`;
CREATE TABLE `paper_question`  (
  `paper_question_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键',
  `parent_paper_question_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父ID',
  `paper_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '试卷ID（paper_info.paper_id）',
  `question_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '题目ID（question_info.question_id）',
  `question_no` int(11) NOT NULL DEFAULT 1 COMMENT '题号（卷内顺序，从1开始）',
  `score` decimal(5, 2) NOT NULL DEFAULT 5.00 COMMENT '本卷该题分值（默认取 question_info.default_score，可调整）',
  `sort_order` int(11) NULL DEFAULT NULL COMMENT '题目排序',
  `group_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分组名称',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`paper_question_id`) USING BTREE,
  UNIQUE INDEX `uk_paper_question`(`paper_id`, `question_id`) USING BTREE,
  INDEX `idx_pq_paper`(`paper_id`, `question_no`) USING BTREE,
  INDEX `idx_pq_question`(`question_id`) USING BTREE,
  INDEX `idx_pq_parent`(`parent_paper_question_id`) USING BTREE,
  CONSTRAINT `fk_pq_paper` FOREIGN KEY (`paper_id`) REFERENCES `paper_info` (`paper_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_pq_question` FOREIGN KEY (`question_id`) REFERENCES `question_info` (`question_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '试卷题目关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of paper_question
-- ----------------------------
INSERT INTO `paper_question` VALUES ('0759115c93b740a58a00ed1f89789358', NULL, 'paper_java_basic_001', 'q_sa_001', 1, 10.00, 16, '简答题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('0793dbaa63d144f187af1e3c4eb8e1fb', NULL, 'paper_java_basic_001', 'q_sa_005', 5, 10.00, 20, '简答题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('0d5e7c47cde04716ba7798cf5bd65f90', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_sa_001', 1, 10.00, 16, '简答题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('10ae3041a5854e52a151837c08c13052', NULL, '12d19d135a154f018c804a3f24beddf1', 'q_sa_005', 10, 10.00, 10, '1111', '2026-11-20 17:50:56');
INSERT INTO `paper_question` VALUES ('1946fc8979e04a709e346d397c6993ec', NULL, 'paper_java_basic_001', 'q_mc_004', 4, 5.00, 9, '多选题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('19e3ed0260ad4d978d25b1365a8eb73f', NULL, '12d19d135a154f018c804a3f24beddf1', 'q_mc_002', 2, 5.00, 2, '1111', '2026-11-20 17:50:56');
INSERT INTO `paper_question` VALUES ('2675eac1eb94456cb03faadabca9e1fa', NULL, 'paper_java_basic_001', 'q_tf_005', 5, 5.00, 15, '判断题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('280d42d870604e3f8178a111d8f26cd9', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_sc_003', 3, 5.00, 3, '单选题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('28f38c5c05e24b59b51f9b1732175d3a', NULL, 'paper_java_basic_001', 'q_tf_001', 1, 5.00, 11, '判断题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('34f12b0b358f4d689818e5424bd95eea', NULL, 'paper_java_basic_001', 'q_tf_002', 2, 5.00, 12, '判断题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('3ad08d0bf5a44416ba5272a0a676e65d', NULL, '12d19d135a154f018c804a3f24beddf1', 'q_mc_001', 1, 5.00, 1, '1111', '2026-11-20 17:50:56');
INSERT INTO `paper_question` VALUES ('3cf5cf0cb57142338fee904d558e1551', NULL, '12d19d135a154f018c804a3f24beddf1', 'q_mc_004', 4, 5.00, 4, '1111', '2026-11-20 17:50:56');
INSERT INTO `paper_question` VALUES ('3fb4c359f26244e9a38cb0f21cb0743a', NULL, 'paper_java_basic_001', 'q_tf_003', 3, 5.00, 13, '判断题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('4933e3c0e551430490a8d81801385bd2', NULL, '12d19d135a154f018c804a3f24beddf1', 'q_sa_003', 8, 10.00, 8, '1111', '2026-11-20 17:50:56');
INSERT INTO `paper_question` VALUES ('4d23edbaea384315a446f3e161913b5f', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_sc_004', 4, 5.00, 4, '单选题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('51bbab29d1ae49c8a00e77b32f51f01a', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_mc_003', 3, 5.00, 8, '多选题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('51dcbb561a06401e84cb12b806f67088', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_tf_003', 3, 5.00, 13, '判断题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('553ac81c633d4bf6a7b7aec5c3c811bd', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_mc_002', 2, 5.00, 7, '多选题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('58a09adcddf74d218deeb91081c318ac', NULL, '12d19d135a154f018c804a3f24beddf1', 'q_mc_003', 3, 5.00, 3, '1111', '2026-11-20 17:50:56');
INSERT INTO `paper_question` VALUES ('5ab9e02f29724dd3ae8103c800c83bd6', NULL, 'paper_java_basic_001', 'q_sa_003', 3, 10.00, 18, '简答题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('5ba67170c39241cfab42a4e837282494', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_tf_002', 2, 5.00, 12, '判断题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('73d6059e600747a6993934180fe3d4eb', NULL, 'paper_java_basic_001', 'q_mc_005', 5, 5.00, 10, '多选题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('79abe30bb5ab49d6bc937daf9020e4f3', NULL, 'paper_java_basic_001', 'q_sa_002', 2, 10.00, 17, '简答题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('7a0e5317b93542ff9f8f31292868a037', NULL, 'paper_java_basic_001', 'q_sa_004', 4, 10.00, 19, '简答题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('7b14377385c04ae8bbcd069bb6abc35d', NULL, 'paper_java_basic_001', 'q_sc_004', 4, 5.00, 4, '单选题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('7e9e67b0d1dc4f17a016b128e0249400', NULL, '12d19d135a154f018c804a3f24beddf1', 'q_sa_001', 6, 10.00, 6, '1111', '2026-11-20 17:50:56');
INSERT INTO `paper_question` VALUES ('80c92a27e81843c0ae96e98b142c6dfd', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_tf_005', 5, 5.00, 15, '判断题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('8240784edfeb476f9a6f2c6b4ed42c0a', NULL, 'paper_java_basic_001', 'q_mc_002', 2, 5.00, 7, '多选题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('8c1836ef5cf24e9fa918a7e24e348d16', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_tf_004', 4, 5.00, 14, '判断题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('8f3a94e8884644788d641ba33445cc47', NULL, '12d19d135a154f018c804a3f24beddf1', 'q_mc_005', 5, 5.00, 5, '1111', '2026-11-20 17:50:56');
INSERT INTO `paper_question` VALUES ('956d4d2377bc498385bf138e2a2fbb15', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_mc_005', 5, 5.00, 10, '多选题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('96dd7510c7c34dc9bdef1e3faf7894e1', NULL, 'paper_java_basic_001', 'q_sc_003', 3, 5.00, 3, '单选题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('97e18944b7d64a959147bcdf33e91a60', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_mc_004', 4, 5.00, 9, '多选题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('9866870ddf344d468dac70d937d6b067', NULL, 'paper_java_basic_001', 'q_mc_003', 3, 5.00, 8, '多选题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('9c8753480dde432daae043d82ca4c401', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_tf_001', 1, 5.00, 11, '判断题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('a3e609cd02ba4a43b96836a740988f1f', NULL, '12d19d135a154f018c804a3f24beddf1', 'q_sa_002', 7, 10.00, 7, '1111', '2026-11-20 17:50:56');
INSERT INTO `paper_question` VALUES ('a41efc7ac23942c184b61695bad9ece5', NULL, 'paper_java_basic_001', 'q_sc_002', 2, 5.00, 2, '单选题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('aa276cf326c8477b99a2f04375dbb3f3', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_mc_001', 1, 5.00, 6, '多选题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('bc7b47a427394b1ba94705434596015f', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_sa_003', 3, 10.00, 18, '简答题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('c112ae9ee18b4872b00fd879ef641995', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_sa_002', 2, 10.00, 17, '简答题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('c68f14d6326d4ada88e8e87eb596c2e0', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_sa_005', 5, 10.00, 20, '简答题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('c8f226fb9fbf47acab0a88978cf9e321', NULL, '12d19d135a154f018c804a3f24beddf1', 'q_sa_004', 9, 10.00, 9, '1111', '2026-11-20 17:50:56');
INSERT INTO `paper_question` VALUES ('d25b3c5a82cb40769e4bfd587a46959d', NULL, 'paper_java_basic_001', 'q_tf_004', 4, 5.00, 14, '判断题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('d4b38fff689642faa8a60249137c5e85', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_sa_004', 4, 10.00, 19, '简答题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('d7b6a3f58da448a998ae9e808113e3f6', NULL, 'paper_java_basic_001', 'q_mc_001', 1, 5.00, 6, '多选题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('d87956802366438e86eb91c11f4a111d', NULL, 'paper_java_basic_001', 'q_sc_001', 1, 5.00, 1, '单选题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('df304491221c40ef8b5b6893aeaead4e', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_sc_001', 1, 5.00, 1, '单选题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('e370e9bc4d824ce3b7a712c159695390', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_sc_005', 5, 5.00, 5, '单选题', '2026-11-20 23:17:03');
INSERT INTO `paper_question` VALUES ('ebf8e4729446466fa4da794185b18c10', NULL, 'paper_java_basic_001', 'q_sc_005', 5, 5.00, 5, '单选题', '2026-11-19 19:49:32');
INSERT INTO `paper_question` VALUES ('f48c3318fd054688bbb07bee28bccb9d', NULL, '197aab4dde2e440e870b3db82f81c4ec', 'q_sc_002', 2, 5.00, 2, '单选题', '2026-11-20 23:17:03');

-- ----------------------------
-- Table structure for paper_submit
-- ----------------------------
DROP TABLE IF EXISTS `paper_submit`;
CREATE TABLE `paper_submit`  (
  `submit_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '提交ID（UUID）',
  `submit_type` tinyint(4) NOT NULL COMMENT '提交类型：1考试 2课后习题',
  `student_id` bigint(20) NOT NULL COMMENT '学生ID（student.user_id）',
  `class_id` bigint(20) NULL DEFAULT NULL COMMENT '学生班级ID（快照，class_info.class_id）',
  `paper_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '试卷ID（paper_info.paper_id）',
  `paper_type` tinyint(4) NOT NULL COMMENT '试卷类型快照：1课后习题 2考试试卷',
  `exam_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '考试ID（submit_type=1 时有值，exam_info.exam_id）',
  `course_resource_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课后习题资源ID（submit_type=2 时有值，course_resource.id）',
  `course_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程ID（快照，course_info.course_id）',
  `lesson_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课时ID（快照，course_lesson.lesson_id）',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '提交状态：0作答中(草稿) 1已提交待批阅 2批阅完成',
  `submit_time` datetime(0) NULL DEFAULT NULL COMMENT '提交时间（status>=1 时写入）',
  `duration_seconds` int(11) NOT NULL DEFAULT 0 COMMENT '作答用时（秒）',
  `submit_ip` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '提交客户端IP',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`submit_id`) USING BTREE,
  UNIQUE INDEX `uk_submit_exam`(`student_id`, `exam_id`) USING BTREE,
  UNIQUE INDEX `uk_submit_homework`(`student_id`, `course_resource_id`) USING BTREE,
  INDEX `idx_submit_paper`(`paper_id`) USING BTREE,
  INDEX `idx_submit_status`(`submit_type`, `status`) USING BTREE,
  INDEX `idx_submit_exam`(`exam_id`) USING BTREE,
  INDEX `idx_submit_cr`(`course_resource_id`) USING BTREE,
  CONSTRAINT `fk_submit_exam` FOREIGN KEY (`exam_id`) REFERENCES `exam_info` (`exam_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_submit_paper` FOREIGN KEY (`paper_id`) REFERENCES `paper_info` (`paper_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_submit_student` FOREIGN KEY (`student_id`) REFERENCES `student` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '答题提交表（考试/课后习题通用）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of paper_submit
-- ----------------------------
INSERT INTO `paper_submit` VALUES ('481fbbc50c9b4678b89be5661d770a87', 2, 2, 1, '12d19d135a154f018c804a3f24beddf1', 1, NULL, '2184104523234b3793d149d532525678', '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', 2, '2026-12-19 01:12:53', 3, NULL, '2026-12-19 01:12:53', '2026-12-24 19:33:27');
INSERT INTO `paper_submit` VALUES ('9c2c3393bf554f358404425ca2b55646', 1, 2, 1, '197aab4dde2e440e870b3db82f81c4ec', 2, '7cef707ce9394c8aa74a4c85cc956c92', NULL, '71f2c4a8c2024558a1868635bf942bf0', NULL, 2, '2026-12-14 00:52:27', 25, NULL, '2026-12-14 00:52:27', '2026-12-24 20:40:24');
INSERT INTO `paper_submit` VALUES ('e071adea2c744afaaa507724059aba4d', 1, 2, 1, '197aab4dde2e440e870b3db82f81c4ec', 2, 'aa0f3ea1572c415e904833282d30c4fb', NULL, '0c9396beab3c409da6039438c9650d99', NULL, 2, '2026-12-25 20:38:28', 22, NULL, '2026-12-25 20:38:28', '2026-12-25 20:39:13');
INSERT INTO `paper_submit` VALUES ('ef117b9d34fb488fa7070cf0ee109d42', 2, 2, 1, 'paper_java_basic_001', 1, NULL, '4b5e65d90b3d47a58980a8a6c7f883a2', '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', 2, '2026-12-24 20:27:57', 21, NULL, '2026-12-24 20:27:57', '2026-12-24 20:31:05');
INSERT INTO `paper_submit` VALUES ('f376cc3601644abeafc3d47ad114ef02', 2, 2, 1, '12d19d135a154f018c804a3f24beddf1', 1, NULL, 'c8c6a7595fe1496c8b6e3870b9898c58', '803985cc4c114699b8fab6da32d5aec7', 'c6898517f2304add9e3c4adef3654194', 2, '2026-12-25 20:54:18', 14, NULL, '2026-12-25 20:54:18', '2026-12-25 20:54:40');

-- ----------------------------
-- Table structure for paper_submit_answer
-- ----------------------------
DROP TABLE IF EXISTS `paper_submit_answer`;
CREATE TABLE `paper_submit_answer`  (
  `answer_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '答题明细ID（UUID）',
  `submit_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '提交ID（paper_submit.submit_id）',
  `paper_question_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '试卷题目关联ID（paper_question.paper_question_id）',
  `question_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '题目ID（question_info.question_id）',
  `question_type` tinyint(4) NOT NULL COMMENT '题型快照：1单选 2多选 3判断 4简答',
  `question_no` int(11) NOT NULL DEFAULT 0 COMMENT '题号（卷内顺序）',
  `question_score` decimal(6, 2) NOT NULL DEFAULT 0.00 COMMENT '本卷该题满分（paper_question.score 快照）',
  `student_answer` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '学生答案：选择存选项标识(A / A,C，多选升序逗号分隔)；判断存 正确/错误；简答存文本',
  `correct_answer` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '参考答案快照（question_info.answer）',
  `is_correct` tinyint(4) NULL DEFAULT NULL COMMENT '是否正确：1正确 0错误（简答题批阅前为NULL）',
  `score_obtained` decimal(6, 2) NOT NULL DEFAULT 0.00 COMMENT '本题得分（客观题自动写入，主观题批阅后写入）',
  `grade_type` tinyint(4) NOT NULL DEFAULT 1 COMMENT '判分方式：1系统自动 2人工批阅',
  `grader_id` bigint(20) NULL DEFAULT NULL COMMENT '批阅人ID（sys_user.user_id，人工批阅时有值）',
  `grade_time` datetime(0) NULL DEFAULT NULL COMMENT '批阅时间',
  `teacher_comment` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '批阅评语（简答题）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`answer_id`) USING BTREE,
  UNIQUE INDEX `uk_answer_submit_question`(`submit_id`, `question_id`) USING BTREE,
  INDEX `idx_answer_submit`(`submit_id`) USING BTREE,
  INDEX `idx_answer_question`(`question_id`) USING BTREE,
  INDEX `fk_answer_grader`(`grader_id`) USING BTREE,
  CONSTRAINT `fk_answer_grader` FOREIGN KEY (`grader_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_answer_question` FOREIGN KEY (`question_id`) REFERENCES `question_info` (`question_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_answer_submit` FOREIGN KEY (`submit_id`) REFERENCES `paper_submit` (`submit_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生答题明细表（含自动/人工判分）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of paper_submit_answer
-- ----------------------------
INSERT INTO `paper_submit_answer` VALUES ('003f6ac0da0c4e288c55180ef8e7c35d', '9c2c3393bf554f358404425ca2b55646', '9c8753480dde432daae043d82ca4c401', 'q_tf_001', 3, 1, 5.00, '错误', '错误', 1, 5.00, 1, NULL, NULL, NULL, '2026-12-14 00:52:27', '2026-12-14 00:52:27');
INSERT INTO `paper_submit_answer` VALUES ('00b91b3eb38e4937b5cd85feefa0ce7b', 'f376cc3601644abeafc3d47ad114ef02', 'a3e609cd02ba4a43b96836a740988f1f', 'q_sa_002', 4, 7, 10.00, '3', 'JVM 是 Java 虚拟机，负责执行字节码；JRE 是运行环境，包含 JVM 和核心类库；JDK 是开发工具包，包含 JRE 和开发工具。', 0, 0.50, 2, 1, '2026-12-25 20:54:40', '', '2026-12-25 20:54:18', '2026-12-25 20:54:40');
INSERT INTO `paper_submit_answer` VALUES ('0d47526dd5ac4210b007c29ea198163b', 'f376cc3601644abeafc3d47ad114ef02', '4933e3c0e551430490a8d81801385bd2', 'q_sa_003', 4, 8, 10.00, '3', 'String 不可变；StringBuilder 可变、非线程安全、性能高；StringBuffer 可变、线程安全但较慢。', 0, 0.50, 2, 1, '2026-12-25 20:54:40', '', '2026-12-25 20:54:18', '2026-12-25 20:54:40');
INSERT INTO `paper_submit_answer` VALUES ('0e3df8fbef5b439bb827445ff4ddf3a0', 'ef117b9d34fb488fa7070cf0ee109d42', 'd87956802366438e86eb91c11f4a111d', 'q_sc_001', 1, 1, 5.00, 'A', 'B', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-24 20:27:57', '2026-12-24 20:27:57');
INSERT INTO `paper_submit_answer` VALUES ('0ead96b1695f48219a6db014ef9e8cf3', '481fbbc50c9b4678b89be5661d770a87', 'a3e609cd02ba4a43b96836a740988f1f', 'q_sa_002', 4, 7, 10.00, '', 'JVM 是 Java 虚拟机，负责执行字节码；JRE 是运行环境，包含 JVM 和核心类库；JDK 是开发工具包，包含 JRE 和开发工具。', 1, 10.00, 2, 1, '2026-12-24 19:33:27', '2222你好', '2026-12-19 01:12:53', '2026-12-24 19:33:27');
INSERT INTO `paper_submit_answer` VALUES ('138b8057ab3d4c9ebf8e56bf9b1c9410', 'e071adea2c744afaaa507724059aba4d', 'c68f14d6326d4ada88e8e87eb596c2e0', 'q_sa_005', 4, 5, 10.00, '4', '基于数组 + 链表 + 红黑树；通过 hash 定位桶，冲突用链表，链表过长且容量足够时转红黑树；扩容时重新分配。', 0, 0.50, 2, 1, '2026-12-25 20:39:13', '', '2026-12-25 20:38:28', '2026-12-25 20:39:13');
INSERT INTO `paper_submit_answer` VALUES ('16fca3263b3e47d58d470bce9533e78e', 'ef117b9d34fb488fa7070cf0ee109d42', '8240784edfeb476f9a6f2c6b4ed42c0a', 'q_mc_002', 2, 2, 5.00, 'B,C', 'A,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-24 20:27:57', '2026-12-24 20:27:57');
INSERT INTO `paper_submit_answer` VALUES ('1764c0cf07cb4ede8efae819d0a87f08', 'ef117b9d34fb488fa7070cf0ee109d42', '2675eac1eb94456cb03faadabca9e1fa', 'q_tf_005', 3, 5, 5.00, '正确', '错误', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-24 20:27:57', '2026-12-24 20:27:57');
INSERT INTO `paper_submit_answer` VALUES ('19fe9480742a4245b79abdf63e5f851b', '9c2c3393bf554f358404425ca2b55646', '51bbab29d1ae49c8a00e77b32f51f01a', 'q_mc_003', 2, 3, 5.00, 'B,C', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-14 00:52:27', '2026-12-14 00:52:27');
INSERT INTO `paper_submit_answer` VALUES ('208ea97211e14868b85a26fdfdb3d359', 'ef117b9d34fb488fa7070cf0ee109d42', '9866870ddf344d468dac70d937d6b067', 'q_mc_003', 2, 3, 5.00, 'A,C', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-24 20:27:57', '2026-12-24 20:27:57');
INSERT INTO `paper_submit_answer` VALUES ('25514f4771394942b8e12256c9fd6e53', 'e071adea2c744afaaa507724059aba4d', '4d23edbaea384315a446f3e161913b5f', 'q_sc_004', 1, 4, 5.00, 'B', 'B', 1, 5.00, 1, NULL, NULL, NULL, '2026-12-25 20:38:28', '2026-12-25 20:38:28');
INSERT INTO `paper_submit_answer` VALUES ('27acccc48b084fd28da922f73e4d1ea5', 'e071adea2c744afaaa507724059aba4d', 'df304491221c40ef8b5b6893aeaead4e', 'q_sc_001', 1, 1, 5.00, 'A', 'B', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-25 20:38:28', '2026-12-25 20:38:28');
INSERT INTO `paper_submit_answer` VALUES ('2b818d46cba04f2094e8ab8f12aafc5d', 'e071adea2c744afaaa507724059aba4d', 'e370e9bc4d824ce3b7a712c159695390', 'q_sc_005', 1, 5, 5.00, 'C', 'C', 1, 5.00, 1, NULL, NULL, NULL, '2026-12-25 20:38:28', '2026-12-25 20:38:28');
INSERT INTO `paper_submit_answer` VALUES ('2e3ba59fe7084439bc4ceab8aa969827', 'f376cc3601644abeafc3d47ad114ef02', '10ae3041a5854e52a151837c08c13052', 'q_sa_005', 4, 10, 10.00, '3', '基于数组 + 链表 + 红黑树；通过 hash 定位桶，冲突用链表，链表过长且容量足够时转红黑树；扩容时重新分配。', 0, 0.50, 2, 1, '2026-12-25 20:54:40', '', '2026-12-25 20:54:18', '2026-12-25 20:54:40');
INSERT INTO `paper_submit_answer` VALUES ('35487bf696814876b5984e570baeccc3', 'e071adea2c744afaaa507724059aba4d', '8c1836ef5cf24e9fa918a7e24e348d16', 'q_tf_004', 3, 4, 5.00, '正确', '错误', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-25 20:38:28', '2026-12-25 20:38:28');
INSERT INTO `paper_submit_answer` VALUES ('3e65e344e7104fd5a5ec074cea14011d', 'e071adea2c744afaaa507724059aba4d', 'c112ae9ee18b4872b00fd879ef641995', 'q_sa_002', 4, 2, 10.00, '3', 'JVM 是 Java 虚拟机，负责执行字节码；JRE 是运行环境，包含 JVM 和核心类库；JDK 是开发工具包，包含 JRE 和开发工具。', 0, 0.50, 2, 1, '2026-12-25 20:39:13', '', '2026-12-25 20:38:28', '2026-12-25 20:39:13');
INSERT INTO `paper_submit_answer` VALUES ('3f6330ad2ee945a1ba84690662d92598', 'ef117b9d34fb488fa7070cf0ee109d42', '1946fc8979e04a709e346d397c6993ec', 'q_mc_004', 2, 4, 5.00, 'A,C', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-24 20:27:57', '2026-12-24 20:27:57');
INSERT INTO `paper_submit_answer` VALUES ('3fc99bb84d7f463199c8d1920ecdf31c', 'ef117b9d34fb488fa7070cf0ee109d42', '0759115c93b740a58a00ed1f89789358', 'q_sa_001', 4, 1, 10.00, '', '== 对基本类型比较值，对引用类型比较引用地址；equals 是 Object 的方法，默认比较引用地址，常被重写为比较内容。', 0, 0.50, 2, 1, '2026-12-24 20:31:05', '', '2026-12-24 20:27:57', '2026-12-24 20:31:05');
INSERT INTO `paper_submit_answer` VALUES ('47c0f16bba4544cc90ea8c3fc3819df4', 'ef117b9d34fb488fa7070cf0ee109d42', '0793dbaa63d144f187af1e3c4eb8e1fb', 'q_sa_005', 4, 5, 10.00, '', '基于数组 + 链表 + 红黑树；通过 hash 定位桶，冲突用链表，链表过长且容量足够时转红黑树；扩容时重新分配。', 0, 0.50, 2, 1, '2026-12-24 20:31:05', '', '2026-12-24 20:27:57', '2026-12-24 20:31:05');
INSERT INTO `paper_submit_answer` VALUES ('481550f66202481d969bbf327165bc2e', 'ef117b9d34fb488fa7070cf0ee109d42', '3fb4c359f26244e9a38cb0f21cb0743a', 'q_tf_003', 3, 3, 5.00, '正确', '正确', 1, 5.00, 1, NULL, NULL, NULL, '2026-12-24 20:27:57', '2026-12-24 20:27:57');
INSERT INTO `paper_submit_answer` VALUES ('4905afe03d284fafa06aca4bb7705d2b', 'f376cc3601644abeafc3d47ad114ef02', '8f3a94e8884644788d641ba33445cc47', 'q_mc_005', 2, 5, 5.00, 'B,C', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-25 20:54:18', '2026-12-25 20:54:18');
INSERT INTO `paper_submit_answer` VALUES ('4ad0e50f41f14bfdaafc1cf8b093080b', '481fbbc50c9b4678b89be5661d770a87', '58a09adcddf74d218deeb91081c318ac', 'q_mc_003', 2, 3, 5.00, '', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-19 01:12:53', '2026-12-19 01:12:53');
INSERT INTO `paper_submit_answer` VALUES ('4adfabd4794741bcb37cc20937d77450', '9c2c3393bf554f358404425ca2b55646', 'df304491221c40ef8b5b6893aeaead4e', 'q_sc_001', 1, 1, 5.00, 'A', 'B', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-14 00:52:27', '2026-12-14 00:52:27');
INSERT INTO `paper_submit_answer` VALUES ('4d21f209daaf42a89a9dde05033296ef', '9c2c3393bf554f358404425ca2b55646', '956d4d2377bc498385bf138e2a2fbb15', 'q_mc_005', 2, 5, 5.00, 'B,C', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-14 00:52:27', '2026-12-14 00:52:27');
INSERT INTO `paper_submit_answer` VALUES ('4d6f2f962480489097c5f58d249f593f', '9c2c3393bf554f358404425ca2b55646', 'c68f14d6326d4ada88e8e87eb596c2e0', 'q_sa_005', 4, 5, 10.00, '2', '基于数组 + 链表 + 红黑树；通过 hash 定位桶，冲突用链表，链表过长且容量足够时转红黑树；扩容时重新分配。', 0, 1.00, 2, 1, '2026-12-24 20:40:24', '', '2026-12-14 00:52:27', '2026-12-24 20:40:24');
INSERT INTO `paper_submit_answer` VALUES ('52773dd2437f4fac8730d6acf98c68bc', 'ef117b9d34fb488fa7070cf0ee109d42', '7b14377385c04ae8bbcd069bb6abc35d', 'q_sc_004', 1, 4, 5.00, 'B', 'B', 1, 5.00, 1, NULL, NULL, NULL, '2026-12-24 20:27:57', '2026-12-24 20:27:57');
INSERT INTO `paper_submit_answer` VALUES ('53bd940a839a48e986e15d11ac6bb3e7', 'e071adea2c744afaaa507724059aba4d', 'd4b38fff689642faa8a60249137c5e85', 'q_sa_004', 4, 4, 10.00, '2', 'ArrayList 基于数组，查询快、增删可能扩容；LinkedList 基于双向链表，增删快、查询需遍历。', 0, 0.50, 2, 1, '2026-12-25 20:39:13', '', '2026-12-25 20:38:28', '2026-12-25 20:39:13');
INSERT INTO `paper_submit_answer` VALUES ('5595d27810394b9fb84bcd95276416d6', 'e071adea2c744afaaa507724059aba4d', '280d42d870604e3f8178a111d8f26cd9', 'q_sc_003', 1, 3, 5.00, 'A', 'C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-25 20:38:28', '2026-12-25 20:38:28');
INSERT INTO `paper_submit_answer` VALUES ('569425f64fb949c19aebafb8b8796c49', 'e071adea2c744afaaa507724059aba4d', '553ac81c633d4bf6a7b7aec5c3c811bd', 'q_mc_002', 2, 2, 5.00, 'C,D', 'A,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-25 20:38:28', '2026-12-25 20:38:28');
INSERT INTO `paper_submit_answer` VALUES ('5b0c287805a64f79b97b03fbce8dfddb', 'ef117b9d34fb488fa7070cf0ee109d42', '34f12b0b358f4d689818e5424bd95eea', 'q_tf_002', 3, 2, 5.00, '正确', '错误', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-24 20:27:57', '2026-12-24 20:27:57');
INSERT INTO `paper_submit_answer` VALUES ('5b86e96c03c24ff5b80e2f6227f0c918', '9c2c3393bf554f358404425ca2b55646', 'c112ae9ee18b4872b00fd879ef641995', 'q_sa_002', 4, 2, 10.00, '2', 'JVM 是 Java 虚拟机，负责执行字节码；JRE 是运行环境，包含 JVM 和核心类库；JDK 是开发工具包，包含 JRE 和开发工具。', 0, 0.50, 2, 1, '2026-12-24 20:37:12', '', '2026-12-14 00:52:27', '2026-12-24 20:37:12');
INSERT INTO `paper_submit_answer` VALUES ('5f6fa9abc1554d0dbf668f6ed81cd4df', 'f376cc3601644abeafc3d47ad114ef02', '7e9e67b0d1dc4f17a016b128e0249400', 'q_sa_001', 4, 6, 10.00, '3', '== 对基本类型比较值，对引用类型比较引用地址；equals 是 Object 的方法，默认比较引用地址，常被重写为比较内容。', 0, 0.50, 2, 1, '2026-12-25 20:54:40', '', '2026-12-25 20:54:18', '2026-12-25 20:54:40');
INSERT INTO `paper_submit_answer` VALUES ('6bdf68db5d3d412a943eda3508fa65ff', 'ef117b9d34fb488fa7070cf0ee109d42', '7a0e5317b93542ff9f8f31292868a037', 'q_sa_004', 4, 4, 10.00, '', 'ArrayList 基于数组，查询快、增删可能扩容；LinkedList 基于双向链表，增删快、查询需遍历。', 0, 0.50, 2, 1, '2026-12-24 20:31:05', '', '2026-12-24 20:27:57', '2026-12-24 20:31:05');
INSERT INTO `paper_submit_answer` VALUES ('714865dd5a4c4346a0ac7c8e7af0f30b', 'e071adea2c744afaaa507724059aba4d', '5ba67170c39241cfab42a4e837282494', 'q_tf_002', 3, 2, 5.00, '正确', '错误', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-25 20:38:28', '2026-12-25 20:38:28');
INSERT INTO `paper_submit_answer` VALUES ('77799bd534674096bd1b11787e56c927', '481fbbc50c9b4678b89be5661d770a87', 'c8f226fb9fbf47acab0a88978cf9e321', 'q_sa_004', 4, 9, 10.00, '', 'ArrayList 基于数组，查询快、增删可能扩容；LinkedList 基于双向链表，增删快、查询需遍历。', 0, 1.50, 2, 1, '2026-12-24 19:27:00', '222', '2026-12-19 01:12:53', '2026-12-24 19:27:00');
INSERT INTO `paper_submit_answer` VALUES ('79642ee67c95494e9572b627f68a01c4', '481fbbc50c9b4678b89be5661d770a87', '3ad08d0bf5a44416ba5272a0a676e65d', 'q_mc_001', 2, 1, 5.00, '', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-19 01:12:53', '2026-12-19 01:12:53');
INSERT INTO `paper_submit_answer` VALUES ('7d86fa327c6e448dbec7a21b6ae073ef', 'f376cc3601644abeafc3d47ad114ef02', 'c8f226fb9fbf47acab0a88978cf9e321', 'q_sa_004', 4, 9, 10.00, '3', 'ArrayList 基于数组，查询快、增删可能扩容；LinkedList 基于双向链表，增删快、查询需遍历。', 0, 0.50, 2, 1, '2026-12-25 20:54:40', '', '2026-12-25 20:54:18', '2026-12-25 20:54:40');
INSERT INTO `paper_submit_answer` VALUES ('801cd46684ba4cb1bd31d9c4970b76e9', '9c2c3393bf554f358404425ca2b55646', '51dcbb561a06401e84cb12b806f67088', 'q_tf_003', 3, 3, 5.00, '正确', '正确', 1, 5.00, 1, NULL, NULL, NULL, '2026-12-14 00:52:27', '2026-12-14 00:52:27');
INSERT INTO `paper_submit_answer` VALUES ('837c352f096a46b5a2d0709b110cecdf', '9c2c3393bf554f358404425ca2b55646', '0d5e7c47cde04716ba7798cf5bd65f90', 'q_sa_001', 4, 1, 10.00, '2', '== 对基本类型比较值，对引用类型比较引用地址；equals 是 Object 的方法，默认比较引用地址，常被重写为比较内容。', 0, 0.50, 2, 1, '2026-12-24 20:37:12', '', '2026-12-14 00:52:27', '2026-12-24 20:37:12');
INSERT INTO `paper_submit_answer` VALUES ('85c6f776e581449cad17574624a9ed36', 'e071adea2c744afaaa507724059aba4d', '51bbab29d1ae49c8a00e77b32f51f01a', 'q_mc_003', 2, 3, 5.00, 'B,C', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-25 20:38:28', '2026-12-25 20:38:28');
INSERT INTO `paper_submit_answer` VALUES ('8a9dd46cc74546bd900a611228435a12', 'ef117b9d34fb488fa7070cf0ee109d42', 'a41efc7ac23942c184b61695bad9ece5', 'q_sc_002', 1, 2, 5.00, 'B', 'B', 1, 5.00, 1, NULL, NULL, NULL, '2026-12-24 20:27:57', '2026-12-24 20:27:57');
INSERT INTO `paper_submit_answer` VALUES ('8ceee73cb98647109cdcdc8133f732c1', 'ef117b9d34fb488fa7070cf0ee109d42', '5ab9e02f29724dd3ae8103c800c83bd6', 'q_sa_003', 4, 3, 10.00, '', 'String 不可变；StringBuilder 可变、非线程安全、性能高；StringBuffer 可变、线程安全但较慢。', 0, 0.50, 2, 1, '2026-12-24 20:31:05', '', '2026-12-24 20:27:57', '2026-12-24 20:31:05');
INSERT INTO `paper_submit_answer` VALUES ('97eca26fe9254be6b944ade1f9b80bc2', 'e071adea2c744afaaa507724059aba4d', '9c8753480dde432daae043d82ca4c401', 'q_tf_001', 3, 1, 5.00, '正确', '错误', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-25 20:38:28', '2026-12-25 20:38:28');
INSERT INTO `paper_submit_answer` VALUES ('99fcb9b816bc4861be010c0d26e2f71b', 'ef117b9d34fb488fa7070cf0ee109d42', 'd25b3c5a82cb40769e4bfd587a46959d', 'q_tf_004', 3, 4, 5.00, '正确', '错误', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-24 20:27:57', '2026-12-24 20:27:57');
INSERT INTO `paper_submit_answer` VALUES ('9ba4d2a93a104b7486a0e6e67fb9828b', 'ef117b9d34fb488fa7070cf0ee109d42', '79abe30bb5ab49d6bc937daf9020e4f3', 'q_sa_002', 4, 2, 10.00, '', 'JVM 是 Java 虚拟机，负责执行字节码；JRE 是运行环境，包含 JVM 和核心类库；JDK 是开发工具包，包含 JRE 和开发工具。', 0, 0.50, 2, 1, '2026-12-24 20:31:05', '', '2026-12-24 20:27:57', '2026-12-24 20:31:05');
INSERT INTO `paper_submit_answer` VALUES ('9d7906a54bfd4b6b98c8907b1285c80d', '9c2c3393bf554f358404425ca2b55646', '5ba67170c39241cfab42a4e837282494', 'q_tf_002', 3, 2, 5.00, '正确', '错误', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-14 00:52:27', '2026-12-14 00:52:27');
INSERT INTO `paper_submit_answer` VALUES ('9f64b21bf85c4ecfb864c96f8e4979db', 'f376cc3601644abeafc3d47ad114ef02', '3ad08d0bf5a44416ba5272a0a676e65d', 'q_mc_001', 2, 1, 5.00, 'B', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-25 20:54:18', '2026-12-25 20:54:18');
INSERT INTO `paper_submit_answer` VALUES ('a28494a40da84c39978a9b722e6c5a64', '9c2c3393bf554f358404425ca2b55646', '8c1836ef5cf24e9fa918a7e24e348d16', 'q_tf_004', 3, 4, 5.00, '正确', '错误', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-14 00:52:27', '2026-12-14 00:52:27');
INSERT INTO `paper_submit_answer` VALUES ('a4033b0666874f85a70a95be97b8a41d', '9c2c3393bf554f358404425ca2b55646', '553ac81c633d4bf6a7b7aec5c3c811bd', 'q_mc_002', 2, 2, 5.00, 'B,C', 'A,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-14 00:52:27', '2026-12-14 00:52:27');
INSERT INTO `paper_submit_answer` VALUES ('a6d0b04decfc4132b3008a6d6fda0f27', 'e071adea2c744afaaa507724059aba4d', 'bc7b47a427394b1ba94705434596015f', 'q_sa_003', 4, 3, 10.00, '3', 'String 不可变；StringBuilder 可变、非线程安全、性能高；StringBuffer 可变、线程安全但较慢。', 0, 0.50, 2, 1, '2026-12-25 20:39:13', '', '2026-12-25 20:38:28', '2026-12-25 20:39:13');
INSERT INTO `paper_submit_answer` VALUES ('a7fbdd203c1b4a13b0d20b45324de3d4', '481fbbc50c9b4678b89be5661d770a87', '10ae3041a5854e52a151837c08c13052', 'q_sa_005', 4, 10, 10.00, '', '基于数组 + 链表 + 红黑树；通过 hash 定位桶，冲突用链表，链表过长且容量足够时转红黑树；扩容时重新分配。', 0, 1.00, 2, 1, '2026-12-24 19:27:03', '222', '2026-12-19 01:12:53', '2026-12-24 19:27:03');
INSERT INTO `paper_submit_answer` VALUES ('b6acec0f25724d90bba2b00ac27f777d', 'ef117b9d34fb488fa7070cf0ee109d42', '96dd7510c7c34dc9bdef1e3faf7894e1', 'q_sc_003', 1, 3, 5.00, 'B', 'C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-24 20:27:57', '2026-12-24 20:27:57');
INSERT INTO `paper_submit_answer` VALUES ('ba26e5f4cb2f46939e847a79ec861124', 'f376cc3601644abeafc3d47ad114ef02', '19e3ed0260ad4d978d25b1365a8eb73f', 'q_mc_002', 2, 2, 5.00, 'C', 'A,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-25 20:54:18', '2026-12-25 20:54:18');
INSERT INTO `paper_submit_answer` VALUES ('bb39aa29a80b4174874a2863ae3a06e0', 'f376cc3601644abeafc3d47ad114ef02', '58a09adcddf74d218deeb91081c318ac', 'q_mc_003', 2, 3, 5.00, 'A,C', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-25 20:54:18', '2026-12-25 20:54:18');
INSERT INTO `paper_submit_answer` VALUES ('bd736dd11d434fce8b2ff32844c14f52', 'ef117b9d34fb488fa7070cf0ee109d42', 'ebf8e4729446466fa4da794185b18c10', 'q_sc_005', 1, 5, 5.00, 'C', 'C', 1, 5.00, 1, NULL, NULL, NULL, '2026-12-24 20:27:57', '2026-12-24 20:27:57');
INSERT INTO `paper_submit_answer` VALUES ('be020fa5d5d14a60a036693bf2e6dc9e', '481fbbc50c9b4678b89be5661d770a87', '19e3ed0260ad4d978d25b1365a8eb73f', 'q_mc_002', 2, 2, 5.00, '', 'A,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-19 01:12:53', '2026-12-19 01:12:53');
INSERT INTO `paper_submit_answer` VALUES ('bf74d26bed6a427f9a2cd14d726c15dc', '481fbbc50c9b4678b89be5661d770a87', '7e9e67b0d1dc4f17a016b128e0249400', 'q_sa_001', 4, 6, 10.00, '', '== 对基本类型比较值，对引用类型比较引用地址；equals 是 Object 的方法，默认比较引用地址，常被重写为比较内容。', 0, 4.00, 2, 1, '2026-12-24 19:33:27', '2', '2026-12-19 01:12:53', '2026-12-24 19:33:27');
INSERT INTO `paper_submit_answer` VALUES ('bfc90998a960478fb5cddfc221710818', '9c2c3393bf554f358404425ca2b55646', '280d42d870604e3f8178a111d8f26cd9', 'q_sc_003', 1, 3, 5.00, 'A', 'C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-14 00:52:27', '2026-12-14 00:52:27');
INSERT INTO `paper_submit_answer` VALUES ('c27f848c185746bca63bb81ca020dcb5', '481fbbc50c9b4678b89be5661d770a87', '3cf5cf0cb57142338fee904d558e1551', 'q_mc_004', 2, 4, 5.00, '', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-19 01:12:53', '2026-12-19 01:12:53');
INSERT INTO `paper_submit_answer` VALUES ('c7f53c543f1a4bb991ef79b963412e47', 'ef117b9d34fb488fa7070cf0ee109d42', 'd7b6a3f58da448a998ae9e808113e3f6', 'q_mc_001', 2, 1, 5.00, 'B,D', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-24 20:27:57', '2026-12-24 20:27:57');
INSERT INTO `paper_submit_answer` VALUES ('cb16a4a2328042e79b1fd6ccc88f3835', 'e071adea2c744afaaa507724059aba4d', '80c92a27e81843c0ae96e98b142c6dfd', 'q_tf_005', 3, 5, 5.00, '正确', '错误', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-25 20:38:28', '2026-12-25 20:38:28');
INSERT INTO `paper_submit_answer` VALUES ('cbea718cde8e45c0bb2fd1413f138103', '9c2c3393bf554f358404425ca2b55646', '97e18944b7d64a959147bcdf33e91a60', 'q_mc_004', 2, 4, 5.00, 'B,C', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-14 00:52:27', '2026-12-14 00:52:27');
INSERT INTO `paper_submit_answer` VALUES ('ce99097322574632aabd70656a5b7493', '9c2c3393bf554f358404425ca2b55646', 'bc7b47a427394b1ba94705434596015f', 'q_sa_003', 4, 3, 10.00, '2', 'String 不可变；StringBuilder 可变、非线程安全、性能高；StringBuffer 可变、线程安全但较慢。', 0, 0.50, 2, 1, '2026-12-24 20:37:12', '', '2026-12-14 00:52:27', '2026-12-24 20:37:12');
INSERT INTO `paper_submit_answer` VALUES ('cfced651b8a74c15ac1fada55f65802f', '9c2c3393bf554f358404425ca2b55646', 'f48c3318fd054688bbb07bee28bccb9d', 'q_sc_002', 1, 2, 5.00, 'A', 'B', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-14 00:52:27', '2026-12-14 00:52:27');
INSERT INTO `paper_submit_answer` VALUES ('d149782b299b4a8bb3d83c432671f3a7', 'e071adea2c744afaaa507724059aba4d', '51dcbb561a06401e84cb12b806f67088', 'q_tf_003', 3, 3, 5.00, '正确', '正确', 1, 5.00, 1, NULL, NULL, NULL, '2026-12-25 20:38:28', '2026-12-25 20:38:28');
INSERT INTO `paper_submit_answer` VALUES ('d824e671953e4ab88f0f397a4bc754fc', 'ef117b9d34fb488fa7070cf0ee109d42', '28f38c5c05e24b59b51f9b1732175d3a', 'q_tf_001', 3, 1, 5.00, '正确', '错误', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-24 20:27:57', '2026-12-24 20:27:57');
INSERT INTO `paper_submit_answer` VALUES ('dadd2cec5a8b450288c74654f8c4879e', '481fbbc50c9b4678b89be5661d770a87', '8f3a94e8884644788d641ba33445cc47', 'q_mc_005', 2, 5, 5.00, '', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-19 01:12:53', '2026-12-19 01:12:53');
INSERT INTO `paper_submit_answer` VALUES ('db2924385bdb4a58af556d361ffac98d', 'ef117b9d34fb488fa7070cf0ee109d42', '73d6059e600747a6993934180fe3d4eb', 'q_mc_005', 2, 5, 5.00, 'B,C', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-24 20:27:57', '2026-12-24 20:27:57');
INSERT INTO `paper_submit_answer` VALUES ('e1cccc1239e540ebaede328bc5dff055', 'e071adea2c744afaaa507724059aba4d', '956d4d2377bc498385bf138e2a2fbb15', 'q_mc_005', 2, 5, 5.00, 'B,C', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-25 20:38:28', '2026-12-25 20:38:28');
INSERT INTO `paper_submit_answer` VALUES ('e661851e31c04ba3ab6b4584770c6bb4', '9c2c3393bf554f358404425ca2b55646', 'e370e9bc4d824ce3b7a712c159695390', 'q_sc_005', 1, 5, 5.00, 'A', 'C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-14 00:52:27', '2026-12-14 00:52:27');
INSERT INTO `paper_submit_answer` VALUES ('e81ee0984db249d3a0d1733e5002da8f', 'e071adea2c744afaaa507724059aba4d', 'aa276cf326c8477b99a2f04375dbb3f3', 'q_mc_001', 2, 1, 5.00, 'B,C', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-25 20:38:28', '2026-12-25 20:38:28');
INSERT INTO `paper_submit_answer` VALUES ('e8c58efb302c4fb6a8f8a82fca800190', 'e071adea2c744afaaa507724059aba4d', '0d5e7c47cde04716ba7798cf5bd65f90', 'q_sa_001', 4, 1, 10.00, 'の', '== 对基本类型比较值，对引用类型比较引用地址；equals 是 Object 的方法，默认比较引用地址，常被重写为比较内容。', 0, 0.50, 2, 1, '2026-12-25 20:39:13', '', '2026-12-25 20:38:28', '2026-12-25 20:39:13');
INSERT INTO `paper_submit_answer` VALUES ('eb8e9e3335d04db3ae8eda343f540277', '9c2c3393bf554f358404425ca2b55646', '4d23edbaea384315a446f3e161913b5f', 'q_sc_004', 1, 4, 5.00, 'A', 'B', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-14 00:52:27', '2026-12-14 00:52:27');
INSERT INTO `paper_submit_answer` VALUES ('ecc3db2060d8422196b93254e2f5d97d', 'f376cc3601644abeafc3d47ad114ef02', '3cf5cf0cb57142338fee904d558e1551', 'q_mc_004', 2, 4, 5.00, 'C', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-25 20:54:18', '2026-12-25 20:54:18');
INSERT INTO `paper_submit_answer` VALUES ('ed02797ddad449c29e541f02048608ef', '9c2c3393bf554f358404425ca2b55646', 'aa276cf326c8477b99a2f04375dbb3f3', 'q_mc_001', 2, 1, 5.00, 'B,C', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-14 00:52:27', '2026-12-14 00:52:27');
INSERT INTO `paper_submit_answer` VALUES ('ed0f098b8bb447d6944611c1434482a2', '9c2c3393bf554f358404425ca2b55646', 'd4b38fff689642faa8a60249137c5e85', 'q_sa_004', 4, 4, 10.00, '2', 'ArrayList 基于数组，查询快、增删可能扩容；LinkedList 基于双向链表，增删快、查询需遍历。', 0, 0.50, 2, 1, '2026-12-24 20:37:12', '', '2026-12-14 00:52:27', '2026-12-24 20:37:12');
INSERT INTO `paper_submit_answer` VALUES ('f0f6ff0ff249432dbca14879d7c7fd19', '9c2c3393bf554f358404425ca2b55646', '80c92a27e81843c0ae96e98b142c6dfd', 'q_tf_005', 3, 5, 5.00, '正确', '错误', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-14 00:52:27', '2026-12-14 00:52:27');
INSERT INTO `paper_submit_answer` VALUES ('f17cd5a7324f40e9bab1f66269983c98', 'e071adea2c744afaaa507724059aba4d', 'f48c3318fd054688bbb07bee28bccb9d', 'q_sc_002', 1, 2, 5.00, 'C', 'B', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-25 20:38:28', '2026-12-25 20:38:28');
INSERT INTO `paper_submit_answer` VALUES ('f5a0c8293e1f4c0f8ef2355af94ba086', '481fbbc50c9b4678b89be5661d770a87', '4933e3c0e551430490a8d81801385bd2', 'q_sa_003', 4, 8, 10.00, '', 'String 不可变；StringBuilder 可变、非线程安全、性能高；StringBuffer 可变、线程安全但较慢。', 1, 10.00, 2, 1, '2026-12-24 19:27:11', '22嗡嗡嗡', '2026-12-19 01:12:53', '2026-12-24 19:27:11');
INSERT INTO `paper_submit_answer` VALUES ('ffea38808cb74ff799ba4d7db0b65138', 'e071adea2c744afaaa507724059aba4d', '97e18944b7d64a959147bcdf33e91a60', 'q_mc_004', 2, 4, 5.00, 'B,D', 'A,B,C', 0, 0.00, 1, NULL, NULL, NULL, '2026-12-25 20:38:28', '2026-12-25 20:38:28');

-- ----------------------------
-- Table structure for paper_submit_result
-- ----------------------------
DROP TABLE IF EXISTS `paper_submit_result`;
CREATE TABLE `paper_submit_result`  (
  `result_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '结果ID（UUID）',
  `submit_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '提交ID（paper_submit.submit_id）',
  `student_id` bigint(20) NOT NULL COMMENT '学生ID（student.user_id，冗余便于成绩统计/排行）',
  `paper_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '试卷ID（paper_info.paper_id，冗余）',
  `total_score` decimal(6, 2) NOT NULL DEFAULT 0.00 COMMENT '试卷总分（提交时快照）',
  `objective_score` decimal(6, 2) NOT NULL DEFAULT 0.00 COMMENT '客观题得分（单选/多选/判断自动判分汇总）',
  `subjective_score` decimal(6, 2) NOT NULL DEFAULT 0.00 COMMENT '主观题得分（简答人工批阅汇总）',
  `score` decimal(6, 2) NOT NULL DEFAULT 0.00 COMMENT '最终得分=客观题得分+主观题得分',
  `pass_score` decimal(6, 2) NOT NULL DEFAULT 0.00 COMMENT '及格分（提交时快照，0表示不设）',
  `is_pass` tinyint(4) NULL DEFAULT NULL COMMENT '是否及格：1及格 0不及格（批阅完成前为NULL）',
  `correct_count` int(11) NOT NULL DEFAULT 0 COMMENT '客观题答对题数',
  `wrong_count` int(11) NOT NULL DEFAULT 0 COMMENT '客观题答错题数',
  `subjective_total` int(11) NOT NULL DEFAULT 0 COMMENT '简答题总数',
  `subjective_pending` int(11) NOT NULL DEFAULT 0 COMMENT '未批阅简答题数（0表示主观题已批阅完）',
  `graded_by` bigint(20) NULL DEFAULT NULL COMMENT '最后批阅人ID（sys_user.user_id）',
  `graded_time` datetime(0) NULL DEFAULT NULL COMMENT '批阅完成时间',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`result_id`) USING BTREE,
  UNIQUE INDEX `uk_result_submit`(`submit_id`) USING BTREE,
  INDEX `idx_result_student`(`student_id`) USING BTREE,
  INDEX `idx_result_paper`(`paper_id`) USING BTREE,
  INDEX `idx_result_pass`(`paper_id`, `is_pass`) USING BTREE,
  CONSTRAINT `fk_result_paper` FOREIGN KEY (`paper_id`) REFERENCES `paper_info` (`paper_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_result_student` FOREIGN KEY (`student_id`) REFERENCES `student` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_result_submit` FOREIGN KEY (`submit_id`) REFERENCES `paper_submit` (`submit_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '作答结果表（考试结果信息/成绩汇总）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of paper_submit_result
-- ----------------------------
INSERT INTO `paper_submit_result` VALUES ('56225f3c98754be49227b70bb69492d0', '481fbbc50c9b4678b89be5661d770a87', 2, '12d19d135a154f018c804a3f24beddf1', 75.00, 0.00, 26.50, 26.50, 0.00, 1, 0, 5, 5, 0, 1, '2026-12-24 19:33:27', '2026-12-19 01:12:53', '2026-12-24 19:33:27');
INSERT INTO `paper_submit_result` VALUES ('768d59162be642aa9431f7a49b279410', '9c2c3393bf554f358404425ca2b55646', 2, '197aab4dde2e440e870b3db82f81c4ec', 125.00, 10.00, 3.00, 13.00, 60.00, 0, 2, 13, 5, 0, 1, '2026-12-24 20:40:24', '2026-12-14 00:52:27', '2026-12-24 20:40:24');
INSERT INTO `paper_submit_result` VALUES ('85d5e4aa95a4403898a7cbf0d0c3f97a', 'f376cc3601644abeafc3d47ad114ef02', 2, '12d19d135a154f018c804a3f24beddf1', 75.00, 0.00, 2.50, 2.50, 0.00, 1, 0, 5, 5, 0, 1, '2026-12-25 20:54:40', '2026-12-25 20:54:18', '2026-12-25 20:54:40');
INSERT INTO `paper_submit_result` VALUES ('d6d83b59bc3e411ca4b616f4e5eb2211', 'ef117b9d34fb488fa7070cf0ee109d42', 2, 'paper_java_basic_001', 125.00, 20.00, 2.50, 22.50, 0.00, 1, 4, 11, 5, 0, 1, '2026-12-24 20:31:05', '2026-12-24 20:27:57', '2026-12-24 20:31:05');
INSERT INTO `paper_submit_result` VALUES ('ffe08ea101c946a98520cd0eff94bd30', 'e071adea2c744afaaa507724059aba4d', 2, '197aab4dde2e440e870b3db82f81c4ec', 125.00, 15.00, 2.50, 17.50, 60.00, 0, 3, 12, 5, 0, 1, '2026-12-25 20:39:13', '2026-12-25 20:38:28', '2026-12-25 20:39:13');

-- ----------------------------
-- Table structure for question_info
-- ----------------------------
DROP TABLE IF EXISTS `question_info`;
CREATE TABLE `question_info`  (
  `question_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '题目ID（UUID）',
  `question_type` tinyint(4) NOT NULL COMMENT '题目类型：1单选题 2多选题 3判断题 4简答题',
  `question_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '题干内容',
  `answer` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '参考答案：单选存选项标识（如A）；多选存英文逗号分隔的选项标识（如A,C）；判断库存“正确/错误”；填空、简答存参考答案文本',
  `analysis` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '答案解析',
  `difficulty` tinyint(4) NOT NULL DEFAULT 2 COMMENT '难度：1简单 2中等 3困难',
  `default_score` decimal(5, 2) NOT NULL DEFAULT 5.00 COMMENT '默认分值（组卷时作为初始分值）',
  `knowledge_point` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '知识点/标签，多个用英文逗号分隔',
  `creator_id` bigint(20) NOT NULL COMMENT '创建人ID（sys_user.user_id）',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1正常 0停用',
  `sort_order` int(11) NULL DEFAULT 0 COMMENT '排序权重',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`question_id`) USING BTREE,
  INDEX `idx_question_type`(`question_type`) USING BTREE,
  INDEX `idx_question_creator`(`creator_id`) USING BTREE,
  CONSTRAINT `fk_question_creator` FOREIGN KEY (`creator_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '习题信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of question_info
-- ----------------------------
INSERT INTO `question_info` VALUES ('q_mc_001', 2, '以下哪些是 Java 的基本数据类型？', 'A,B,C', 'byte、short、int 是基本类型；String 是引用类型。', 1, 5.00, 'Java基础,数据类型', 1, 1, 6, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_mc_002', 2, '以下哪些集合类是线程安全的？', 'A,C', 'Vector 和 Hashtable 方法加 synchronized。', 2, 5.00, '集合,并发', 1, 1, 7, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_mc_003', 2, '关于 final 关键字，以下说法正确的是？', 'A,B,C', 'final 可修饰类、方法、变量；不能修饰接口。', 2, 5.00, 'Java基础,关键字', 1, 1, 8, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_mc_004', 2, '以下哪些是 Java 的访问修饰符？', 'A,B,C', 'public、protected、private 是访问修饰符；final 不是。', 1, 5.00, 'Java基础,修饰符', 1, 1, 9, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_mc_005', 2, '以下哪些是线程池的拒绝策略？', 'A,B,C', 'AbortPolicy、CallerRunsPolicy、DiscardPolicy 都是；NotSupportPolicy 不存在。', 3, 5.00, '并发,线程池', 1, 1, 10, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_sa_001', 4, '简述 Java 中 == 和 equals 的区别。', '== 对基本类型比较值，对引用类型比较引用地址；equals 是 Object 的方法，默认比较引用地址，常被重写为比较内容。', '考察引用比较与内容比较。', 2, 10.00, 'Java基础,Object', 1, 1, 16, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_sa_002', 4, '简述 JDK、JRE、JVM 的区别。', 'JVM 是 Java 虚拟机，负责执行字节码；JRE 是运行环境，包含 JVM 和核心类库；JDK 是开发工具包，包含 JRE 和开发工具。', '从运行与开发角度区分。', 2, 10.00, 'Java基础', 1, 1, 17, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_sa_003', 4, '简述 String、StringBuilder、StringBuffer 的区别。', 'String 不可变；StringBuilder 可变、非线程安全、性能高；StringBuffer 可变、线程安全但较慢。', '从可变性与线程安全比较。', 2, 10.00, '字符串', 1, 1, 18, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_sa_004', 4, '简述 ArrayList 和 LinkedList 的区别。', 'ArrayList 基于数组，查询快、增删可能扩容；LinkedList 基于双向链表，增删快、查询需遍历。', '从底层结构推导性能差异。', 2, 10.00, '集合', 1, 1, 19, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_sa_005', 4, '简述 HashMap 的工作原理（JDK 1.8）。', '基于数组 + 链表 + 红黑树；通过 hash 定位桶，冲突用链表，链表过长且容量足够时转红黑树；扩容时重新分配。', '考察哈希定位、冲突处理、树化与扩容。', 3, 10.00, '集合,HashMap', 1, 1, 20, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_sc_001', 1, '在 Java 中，以下哪个关键字用于定义常量？', 'B', 'final 修饰的变量不可再赋值，是常量。', 1, 5.00, 'Java基础,关键字', 1, 1, 1, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_sc_002', 1, 'Java 中 int 类型占多少个字节？', 'B', 'Java 基本类型 int 固定占 4 字节。', 1, 5.00, 'Java基础,数据类型', 1, 1, 2, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_sc_003', 1, '以下哪个集合类是线程安全的？', 'C', 'Vector 方法加了 synchronized；ArrayList、HashMap、HashSet 非线程安全。', 2, 5.00, '集合,并发', 1, 1, 3, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_sc_004', 1, '以下哪个方法用于启动一个线程？', 'B', '调用 start() 才会创建新线程并执行 run()。', 1, 5.00, '多线程', 1, 1, 4, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_sc_005', 1, 'HashMap 在 JDK 1.8 中底层结构是？', 'C', 'JDK 1.8 的 HashMap 是数组 + 链表 + 红黑树。', 2, 5.00, '集合,HashMap', 1, 1, 5, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_tf_001', 3, 'Java 中 String 是基本数据类型。', '错误', 'String 是引用类型。', 1, 5.00, 'Java基础,String', 1, 1, 11, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_tf_002', 3, 'Java 支持多继承（一个类可继承多个类）。', '错误', 'Java 类只支持单继承，接口可多实现。', 1, 5.00, '面向对象,继承', 1, 1, 12, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_tf_003', 3, 'final 修饰的类不能被继承。', '正确', 'final 类不可被继承。', 1, 5.00, 'Java基础,关键字', 1, 1, 13, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_tf_004', 3, 'HashMap 是线程安全的。', '错误', 'HashMap 非线程安全，线程安全可用 ConcurrentHashMap。', 1, 5.00, '集合,HashMap', 1, 1, 14, '2026-11-18 21:30:47', '2026-11-18 21:30:47');
INSERT INTO `question_info` VALUES ('q_tf_005', 3, '调用 Thread 的 run() 方法会创建新线程。', '错误', '直接调 run() 是普通方法调用，start() 才创建新线程。', 2, 5.00, '多线程', 1, 1, 15, '2026-11-18 21:30:47', '2026-11-18 21:30:47');

-- ----------------------------
-- Table structure for question_option
-- ----------------------------
DROP TABLE IF EXISTS `question_option`;
CREATE TABLE `question_option`  (
  `option_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '选项ID(UUID)',
  `question_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '题目ID（question_info.question_id）',
  `option_content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '选项内容',
  `option_label` varchar(5) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '选项标识：A/B/C/D…',
  `is_correct` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否正确项：1是 0否',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`option_id`) USING BTREE,
  UNIQUE INDEX `uk_question_option`(`question_id`, `option_label`) USING BTREE,
  CONSTRAINT `fk_option_question` FOREIGN KEY (`question_id`) REFERENCES `question_info` (`question_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '题目选项表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of question_option
-- ----------------------------
INSERT INTO `question_option` VALUES ('o_mc_001_A', 'q_mc_001', 'byte', 'A', 1, 1, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_001_B', 'q_mc_001', 'short', 'B', 1, 2, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_001_C', 'q_mc_001', 'int', 'C', 1, 3, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_001_D', 'q_mc_001', 'String', 'D', 0, 4, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_002_A', 'q_mc_002', 'Vector', 'A', 1, 1, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_002_B', 'q_mc_002', 'ArrayList', 'B', 0, 2, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_002_C', 'q_mc_002', 'Hashtable', 'C', 1, 3, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_002_D', 'q_mc_002', 'HashMap', 'D', 0, 4, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_003_A', 'q_mc_003', 'final 修饰类不可继承', 'A', 1, 1, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_003_B', 'q_mc_003', 'final 修饰方法不可重写', 'B', 1, 2, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_003_C', 'q_mc_003', 'final 修饰变量不可再赋值', 'C', 1, 3, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_003_D', 'q_mc_003', 'final 可修饰接口', 'D', 0, 4, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_004_A', 'q_mc_004', 'public', 'A', 1, 1, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_004_B', 'q_mc_004', 'protected', 'B', 1, 2, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_004_C', 'q_mc_004', 'private', 'C', 1, 3, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_004_D', 'q_mc_004', 'final', 'D', 0, 4, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_005_A', 'q_mc_005', 'AbortPolicy', 'A', 1, 1, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_005_B', 'q_mc_005', 'CallerRunsPolicy', 'B', 1, 2, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_005_C', 'q_mc_005', 'DiscardPolicy', 'C', 1, 3, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_mc_005_D', 'q_mc_005', 'NotSupportPolicy', 'D', 0, 4, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_001_A', 'q_sc_001', 'static', 'A', 0, 1, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_001_B', 'q_sc_001', 'final', 'B', 1, 2, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_001_C', 'q_sc_001', 'const', 'C', 0, 3, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_001_D', 'q_sc_001', 'abstract', 'D', 0, 4, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_002_A', 'q_sc_002', '2', 'A', 0, 1, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_002_B', 'q_sc_002', '4', 'B', 1, 2, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_002_C', 'q_sc_002', '8', 'C', 0, 3, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_002_D', 'q_sc_002', '与平台有关', 'D', 0, 4, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_003_A', 'q_sc_003', 'ArrayList', 'A', 0, 1, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_003_B', 'q_sc_003', 'HashMap', 'B', 0, 2, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_003_C', 'q_sc_003', 'Vector', 'C', 1, 3, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_003_D', 'q_sc_003', 'HashSet', 'D', 0, 4, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_004_A', 'q_sc_004', 'run()', 'A', 0, 1, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_004_B', 'q_sc_004', 'start()', 'B', 1, 2, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_004_C', 'q_sc_004', 'execute()', 'C', 0, 3, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_004_D', 'q_sc_004', 'call()', 'D', 0, 4, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_005_A', 'q_sc_005', '数组', 'A', 0, 1, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_005_B', 'q_sc_005', '数组 + 链表', 'B', 0, 2, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_005_C', 'q_sc_005', '数组 + 链表 + 红黑树', 'C', 1, 3, '2026-11-18 21:30:47');
INSERT INTO `question_option` VALUES ('o_sc_005_D', 'q_sc_005', '纯红黑树', 'D', 0, 4, '2026-11-18 21:30:47');

-- ----------------------------
-- Table structure for resource_info
-- ----------------------------
DROP TABLE IF EXISTS `resource_info`;
CREATE TABLE `resource_info`  (
  `resource_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '资源ID(UUID)',
  `parent_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '父节点ID，0表示根节点',
  `node_type` tinyint(1) NOT NULL COMMENT '节点类型:1目录 2文件',
  `resource_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '资源名称',
  `resource_type` tinyint(1) NULL DEFAULT NULL COMMENT '资源类型:1 视频 2图片 3文档 4压缩包 5其他（仅文件使用）',
  `resource_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '资源存储路径/URL（仅文件使用）',
  `original_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原始文件名（仅文件使用）',
  `file_size` bigint(20) NULL DEFAULT 0 COMMENT '文件大小（字节，仅文件使用）',
  `file_ext` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件扩展名（仅文件使用）',
  `cover_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '封面图url，（仅视频使用）',
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '资源描述',
  `upload_user_id` int(11) NULL DEFAULT NULL COMMENT '上传用户ID',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态:1上传中 2转码中 3上传成功  4转码失败 5上传失败 （仅文件使用）',
  `sort_order` int(11) NULL DEFAULT 0 COMMENT '排序权重（仅目录使用）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `duration` int(11) NULL DEFAULT NULL COMMENT '视频时长（秒，仅视频使用）',
  `mime_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'MIME类型（仅文件使用）',
  PRIMARY KEY (`resource_id`) USING BTREE,
  INDEX `idx_parent_id`(`parent_id`) USING BTREE,
  INDEX `idx_node_type`(`node_type`) USING BTREE,
  INDEX `idx_resource_type`(`resource_type`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_upload_user_id`(`upload_user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '资源信息表（目录+文件统一存储）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of resource_info
-- ----------------------------
INSERT INTO `resource_info` VALUES ('3b3e0a1d30fe4cba9fc5501b42104c2b', '7b5c9099352a4ffe80f8813c20da7c31', 2, '8bcf72193fcc1dc8bea5dc3380c361f87f433836bd4e8b8ea1ae973d7110a32c.jpg', 2, '202611/3b3e0a1d30fe4cba9fc5501b42104c2b.jpg', '8bcf72193fcc1dc8bea5dc3380c361f87f433836bd4e8b8ea1ae973d7110a32c.jpg', 452818, 'jpg', '202611/3b3e0a1d30fe4cba9fc5501b42104c2b_cover.jpg', NULL, 1, 3, NULL, '2026-11-28 23:10:13', '2026-11-28 23:10:13', 0, 'image/jpeg');
INSERT INTO `resource_info` VALUES ('700fec14d9f84c8fa5ea4756ce19b574', 'f537245236d447c084c8b0d91ebcb6fa', 2, '20260414807918819790 工单模糊.txt', 3, '202611/700fec14d9f84c8fa5ea4756ce19b574.txt', '20260414807918819790 工单模糊.txt', 3351, 'txt', NULL, NULL, 1, 3, NULL, '2026-11-30 12:31:00', '2026-11-30 12:31:00', 0, 'text/plain');
INSERT INTO `resource_info` VALUES ('7b5c9099352a4ffe80f8813c20da7c31', '0', 1, '图片', NULL, NULL, NULL, 0, NULL, NULL, NULL, NULL, 1, 2, '2026-11-17 19:27:42', '2026-11-17 19:27:42', NULL, NULL);
INSERT INTO `resource_info` VALUES ('8b70727ef06344e2af57b867485975a7', '0', 2, '截图扒拉.png', 2, '202611/8b70727ef06344e2af57b867485975a7.png', 'Snipaste_2026-10-28_17-15-21.png', 11851, 'png', '202611/8b70727ef06344e2af57b867485975a7_cover.jpg', '', 3, 3, NULL, '2026-11-17 19:14:57', '2026-11-17 20:12:25', 0, 'image/png');
INSERT INTO `resource_info` VALUES ('8bc6e15907e34ffe81da6619bb807097', 'f537245236d447c084c8b0d91ebcb6fa', 2, '凡人修仙.mp4', 1, '202611/8bc6e15907e34ffe81da6619bb807097/8bc6e15907e34ffe81da6619bb807097.mp4', '196-4K.mp4', 1368309686, 'mp4', '202611/8bc6e15907e34ffe81da6619bb807097/cover.jpg', '', 3, 3, NULL, '2026-11-16 20:39:48', '2026-11-17 19:34:20', 1290, 'video/mp4');
INSERT INTO `resource_info` VALUES ('8e50c958b8634a0fbe78594b54cc80cc', '0', 2, 'Snipaste_2026-10-28_17-15-21.png', 2, '202611/8e50c958b8634a0fbe78594b54cc80cc.png', 'Snipaste_2026-10-28_17-15-21.png', 11851, 'png', '202611/8e50c958b8634a0fbe78594b54cc80cc_cover.jpg', NULL, 4, 3, NULL, '2026-11-22 23:24:51', '2026-11-22 23:24:51', 0, 'image/png');
INSERT INTO `resource_info` VALUES ('976251b36be34550a45fcffb9ce50300', '0', 2, '第一学期课表.xls', 3, '202611/976251b36be34550a45fcffb9ce50300.xls', '第一学期课表.xls', 29184, 'xls', NULL, NULL, 1, 3, NULL, '2026-11-30 12:31:33', '2026-11-30 12:31:33', 0, 'application/vnd.ms-excel');
INSERT INTO `resource_info` VALUES ('d1b8477f69a94cd4a2b56296c915f909', 'f537245236d447c084c8b0d91ebcb6fa', 2, 'Test.mp4', 1, '202611/d1b8477f69a94cd4a2b56296c915f909/d1b8477f69a94cd4a2b56296c915f909.mp4', 'Recording.mp4', 9069347, 'mp4', '202611/d1b8477f69a94cd4a2b56296c915f909/cover.jpg', '', 3, 3, NULL, '2026-11-16 20:11:32', '2026-11-17 19:34:31', 4, 'video/mp4');
INSERT INTO `resource_info` VALUES ('d313422963544b1280703c33073e3cd7', '0', 2, 'Snipaste_2026-10-28_17-15-21.png', 2, '202611/d313422963544b1280703c33073e3cd7.png', 'Snipaste_2026-10-28_17-15-21.png', 11851, 'png', '202611/d313422963544b1280703c33073e3cd7_cover.jpg', NULL, 1, 3, NULL, '2026-11-22 23:25:52', '2026-11-22 23:25:53', 0, 'image/png');
INSERT INTO `resource_info` VALUES ('f537245236d447c084c8b0d91ebcb6fa', '0', 1, '视频', NULL, NULL, NULL, 0, NULL, NULL, NULL, NULL, 1, 1, '2026-11-16 16:06:04', '2026-11-16 16:06:04', NULL, NULL);

-- ----------------------------
-- Table structure for student
-- ----------------------------
DROP TABLE IF EXISTS `student`;
CREATE TABLE `student`  (
  `user_id` bigint(20) NOT NULL COMMENT '关联用户ID（sys_user.user_id，role_type=3）',
  `student_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '学号',
  `class_id` bigint(20) NOT NULL COMMENT '所属班级ID（主修班级）',
  `admission_year` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '入学年份，如 2023',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `uk_student_no`(`student_no`) USING BTREE,
  INDEX `idx_student_class`(`class_id`) USING BTREE,
  CONSTRAINT `fk_student_class` FOREIGN KEY (`class_id`) REFERENCES `class_info` (`class_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_student_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of student
-- ----------------------------
INSERT INTO `student` VALUES (2, '221637', 1, '2026', '2026-11-07 04:01:25', '2026-11-28 21:13:40');
INSERT INTO `student` VALUES (6, '221137', 1, '2022', '2026-11-29 11:42:56', '2026-12-24 19:14:35');

-- ----------------------------
-- Table structure for student_course_progress
-- ----------------------------
DROP TABLE IF EXISTS `student_course_progress`;
CREATE TABLE `student_course_progress`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `student_id` bigint(20) NOT NULL COMMENT '学生ID（student.user_id）',
  `course_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课程ID（course_info.course_id）',
  `progress` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '课程进度百分比：0.00-100.00',
  `learn_seconds` int(11) NOT NULL DEFAULT 0 COMMENT '累计学习时长（秒）',
  `last_lesson_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '最近学习课时ID，用于“继续学习”入口',
  `start_time` datetime(0) NULL DEFAULT NULL COMMENT '首次学习时间',
  `last_study_time` datetime(0) NULL DEFAULT NULL COMMENT '最近学习时间',
  `finish_time` datetime(0) NULL DEFAULT NULL COMMENT '学完时间（进度达到100时写入）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_scp_student_course`(`student_id`, `course_id`) USING BTREE,
  INDEX `idx_scp_course`(`course_id`) USING BTREE,
  INDEX `idx_scp_last_lesson`(`last_lesson_id`) USING BTREE,
  CONSTRAINT `fk_scp_course` FOREIGN KEY (`course_id`) REFERENCES `course_info` (`course_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_scp_last_lesson` FOREIGN KEY (`last_lesson_id`) REFERENCES `course_lesson` (`lesson_id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `fk_scp_student` FOREIGN KEY (`student_id`) REFERENCES `student` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 84 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生课程学习进度表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of student_course_progress
-- ----------------------------
INSERT INTO `student_course_progress` VALUES (1, 2, '0c9396beab3c409da6039438c9650d99', 16.67, 309, 'd497b8a6d2884d0f88920bc39f2af923', '2026-12-11 22:21:51', '2026-12-25 20:51:07', NULL, '2026-12-11 22:22:07', '2026-12-25 20:51:12');
INSERT INTO `student_course_progress` VALUES (29, 2, '71f2c4a8c2024558a1868635bf942bf0', 100.00, 36, '451f826d77804e039de8e551f537f790', '2026-12-11 23:19:01', '2026-12-15 23:26:19', '2026-12-12 00:03:20', '2026-12-11 23:19:09', '2026-12-15 23:26:25');
INSERT INTO `student_course_progress` VALUES (69, 2, '16097b5eb9bf4743be271999eebabb08', 33.33, 4, '0efbc45ce6044204a2232d80e7552219', '2026-12-25 20:48:27', '2026-12-25 20:48:47', NULL, '2026-12-25 20:48:32', '2026-12-25 20:52:45');
INSERT INTO `student_course_progress` VALUES (71, 2, '803985cc4c114699b8fab6da32d5aec7', 50.00, 77, 'c6898517f2304add9e3c4adef3654194', '2026-12-25 20:49:27', '2026-12-25 20:54:44', NULL, '2026-12-25 20:49:32', '2026-12-25 20:54:53');

-- ----------------------------
-- Table structure for student_learn_log
-- ----------------------------
DROP TABLE IF EXISTS `student_learn_log`;
CREATE TABLE `student_learn_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `student_id` bigint(20) NOT NULL COMMENT '学生ID（student.user_id）',
  `course_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课程ID（course_info.course_id）',
  `lesson_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课时ID；非课时学习（如课程级课件）可为空',
  `resource_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学习资源ID（resource_info.resource_id），非资源学习可为空',
  `learn_type` tinyint(4) NOT NULL DEFAULT 1 COMMENT '学习类型：1视频 2课件 3课后习题 4其他',
  `start_time` datetime(0) NOT NULL COMMENT '本次学习开始时间',
  `end_time` datetime(0) NOT NULL COMMENT '本次学习结束时间',
  `duration` int(11) NOT NULL DEFAULT 0 COMMENT '本次学习时长（秒）',
  `start_position` int(11) NOT NULL DEFAULT 0 COMMENT '本次视频起始播放位置（秒）',
  `end_position` int(11) NOT NULL DEFAULT 0 COMMENT '本次视频结束播放位置（秒）',
  `ip` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学习客户端IP',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '落库时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_sll_student_time`(`student_id`, `start_time`) USING BTREE,
  INDEX `idx_sll_course`(`course_id`) USING BTREE,
  INDEX `idx_sll_lesson`(`lesson_id`) USING BTREE,
  INDEX `idx_sll_type`(`learn_type`) USING BTREE,
  CONSTRAINT `fk_sll_course` FOREIGN KEY (`course_id`) REFERENCES `course_info` (`course_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_sll_lesson` FOREIGN KEY (`lesson_id`) REFERENCES `course_lesson` (`lesson_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_sll_student` FOREIGN KEY (`student_id`) REFERENCES `student` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 87 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生学习记录日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of student_learn_log
-- ----------------------------
INSERT INTO `student_learn_log` VALUES (1, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:21:51', '2026-12-11 22:22:01', 10, 0, 10, '0:0:0:0:0:0:0:1', '2026-12-11 22:22:07');
INSERT INTO `student_learn_log` VALUES (2, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:22:00', '2026-12-11 22:22:10', 10, 10, 20, '0:0:0:0:0:0:0:1', '2026-12-11 22:22:17');
INSERT INTO `student_learn_log` VALUES (3, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:22:10', '2026-12-11 22:22:16', 6, 20, 26, '0:0:0:0:0:0:0:1', '2026-12-11 22:22:17');
INSERT INTO `student_learn_log` VALUES (4, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:22:20', '2026-12-11 22:22:30', 10, 26, 36, '0:0:0:0:0:0:0:1', '2026-12-11 22:22:37');
INSERT INTO `student_learn_log` VALUES (5, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:22:30', '2026-12-11 22:22:40', 10, 36, 46, '0:0:0:0:0:0:0:1', '2026-12-11 22:22:47');
INSERT INTO `student_learn_log` VALUES (6, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:22:40', '2026-12-11 22:22:50', 10, 46, 56, '0:0:0:0:0:0:0:1', '2026-12-11 22:22:57');
INSERT INTO `student_learn_log` VALUES (7, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:22:50', '2026-12-11 22:23:00', 10, 56, 66, '0:0:0:0:0:0:0:1', '2026-12-11 22:23:07');
INSERT INTO `student_learn_log` VALUES (8, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:23:00', '2026-12-11 22:23:10', 10, 66, 76, '0:0:0:0:0:0:0:1', '2026-12-11 22:23:17');
INSERT INTO `student_learn_log` VALUES (9, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:23:10', '2026-12-11 22:23:20', 10, 76, 86, '0:0:0:0:0:0:0:1', '2026-12-11 22:23:27');
INSERT INTO `student_learn_log` VALUES (10, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:23:32', '2026-12-11 22:23:42', 10, 86, 108, '0:0:0:0:0:0:0:1', '2026-12-11 22:23:47');
INSERT INTO `student_learn_log` VALUES (11, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:23:42', '2026-12-11 22:23:48', 6, 108, 114, '0:0:0:0:0:0:0:1', '2026-12-11 22:23:57');
INSERT INTO `student_learn_log` VALUES (12, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:23:51', '2026-12-11 22:24:01', 10, 108, 118, '0:0:0:0:0:0:0:1', '2026-12-11 22:24:07');
INSERT INTO `student_learn_log` VALUES (13, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:24:01', '2026-12-11 22:24:11', 10, 118, 128, '0:0:0:0:0:0:0:1', '2026-12-11 22:24:17');
INSERT INTO `student_learn_log` VALUES (14, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:24:11', '2026-12-11 22:24:21', 10, 128, 138, '0:0:0:0:0:0:0:1', '2026-12-11 22:24:27');
INSERT INTO `student_learn_log` VALUES (15, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:24:21', '2026-12-11 22:24:31', 10, 138, 148, '0:0:0:0:0:0:0:1', '2026-12-11 22:24:37');
INSERT INTO `student_learn_log` VALUES (16, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:24:31', '2026-12-11 22:24:41', 10, 148, 158, '0:0:0:0:0:0:0:1', '2026-12-11 22:24:47');
INSERT INTO `student_learn_log` VALUES (17, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:24:41', '2026-12-11 22:24:51', 10, 158, 168, '0:0:0:0:0:0:0:1', '2026-12-11 22:24:57');
INSERT INTO `student_learn_log` VALUES (18, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:41:01', '2026-12-11 22:41:03', 2, 168, 666, '0:0:0:0:0:0:0:1', '2026-12-11 22:41:08');
INSERT INTO `student_learn_log` VALUES (19, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:41:08', '2026-12-11 22:41:15', 7, 168, 175, '0:0:0:0:0:0:0:1', '2026-12-11 22:41:18');
INSERT INTO `student_learn_log` VALUES (20, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:41:15', '2026-12-11 22:41:24', 9, 175, 184, '0:0:0:0:0:0:0:1', '2026-12-11 22:41:28');
INSERT INTO `student_learn_log` VALUES (21, 2, '0c9396beab3c409da6039438c9650d99', '72aebf5d76e94966aa4602068290a39d', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-11 22:41:29', '2026-12-11 22:41:30', 1, 0, 1, '0:0:0:0:0:0:0:1', '2026-12-11 22:41:38');
INSERT INTO `student_learn_log` VALUES (22, 2, '0c9396beab3c409da6039438c9650d99', '66536774386d4d9da6b48f3191325b6f', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:41:56', '2026-12-11 22:41:57', 1, 184, 185, '0:0:0:0:0:0:0:1', '2026-12-11 22:41:58');
INSERT INTO `student_learn_log` VALUES (23, 2, '0c9396beab3c409da6039438c9650d99', '72aebf5d76e94966aa4602068290a39d', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-11 22:41:58', '2026-12-11 22:42:02', 4, 0, 4, '0:0:0:0:0:0:0:1', '2026-12-11 22:42:08');
INSERT INTO `student_learn_log` VALUES (24, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:42:05', '2026-12-11 22:42:06', 1, 175, 176, '0:0:0:0:0:0:0:1', '2026-12-11 22:42:08');
INSERT INTO `student_learn_log` VALUES (25, 2, '0c9396beab3c409da6039438c9650d99', '66536774386d4d9da6b48f3191325b6f', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:42:08', '2026-12-11 22:42:12', 4, 176, 180, '0:0:0:0:0:0:0:1', '2026-12-11 22:42:18');
INSERT INTO `student_learn_log` VALUES (26, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 22:44:28', '2026-12-11 22:44:29', 1, 175, 176, '0:0:0:0:0:0:0:1', '2026-12-11 22:44:39');
INSERT INTO `student_learn_log` VALUES (27, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 23:08:53', '2026-12-11 23:08:57', 4, 666, 670, '0:0:0:0:0:0:0:1', '2026-12-11 23:08:58');
INSERT INTO `student_learn_log` VALUES (28, 2, '0c9396beab3c409da6039438c9650d99', '66536774386d4d9da6b48f3191325b6f', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 23:09:00', '2026-12-11 23:09:01', 1, 185, 186, '0:0:0:0:0:0:0:1', '2026-12-11 23:09:09');
INSERT INTO `student_learn_log` VALUES (29, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 23:17:22', '2026-12-11 23:17:23', 1, 670, 671, '0:0:0:0:0:0:0:1', '2026-12-11 23:17:29');
INSERT INTO `student_learn_log` VALUES (30, 2, '0c9396beab3c409da6039438c9650d99', '72aebf5d76e94966aa4602068290a39d', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-11 23:17:24', '2026-12-11 23:17:25', 1, 0, 1, '0:0:0:0:0:0:0:1', '2026-12-11 23:17:29');
INSERT INTO `student_learn_log` VALUES (31, 2, '0c9396beab3c409da6039438c9650d99', '72aebf5d76e94966aa4602068290a39d', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-11 23:17:28', '2026-12-11 23:17:30', 2, 1, 4, '0:0:0:0:0:0:0:1', '2026-12-11 23:17:39');
INSERT INTO `student_learn_log` VALUES (32, 2, '0c9396beab3c409da6039438c9650d99', '66536774386d4d9da6b48f3191325b6f', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 23:17:33', '2026-12-11 23:17:36', 3, 186, 189, '0:0:0:0:0:0:0:1', '2026-12-11 23:17:39');
INSERT INTO `student_learn_log` VALUES (33, 2, '0c9396beab3c409da6039438c9650d99', 'b74d2f742fa04b889558adcb106788c7', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-11 23:17:37', '2026-12-11 23:17:39', 2, 0, 2, '0:0:0:0:0:0:0:1', '2026-12-11 23:17:39');
INSERT INTO `student_learn_log` VALUES (34, 2, '71f2c4a8c2024558a1868635bf942bf0', '451f826d77804e039de8e551f537f790', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-11 23:19:01', '2026-12-11 23:19:04', 3, 0, 4, '0:0:0:0:0:0:0:1', '2026-12-11 23:19:09');
INSERT INTO `student_learn_log` VALUES (35, 2, '71f2c4a8c2024558a1868635bf942bf0', '451f826d77804e039de8e551f537f790', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-11 23:19:09', '2026-12-11 23:19:13', 4, 0, 4, '0:0:0:0:0:0:0:1', '2026-12-11 23:19:19');
INSERT INTO `student_learn_log` VALUES (36, 2, '71f2c4a8c2024558a1868635bf942bf0', 'dac4a948a2504db58c4ef89a2724b5f5', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-11 23:54:05', '2026-12-11 23:54:09', 4, 0, 4, '0:0:0:0:0:0:0:1', '2026-12-11 23:54:12');
INSERT INTO `student_learn_log` VALUES (37, 2, '71f2c4a8c2024558a1868635bf942bf0', '53715bc386b34a81904d184632c0487a', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-12 00:02:23', '2026-12-12 00:02:24', 1, 0, 1, '0:0:0:0:0:0:0:1', '2026-12-12 00:02:32');
INSERT INTO `student_learn_log` VALUES (38, 2, '71f2c4a8c2024558a1868635bf942bf0', '53715bc386b34a81904d184632c0487a', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-12 00:03:04', '2026-12-12 00:03:07', 3, 1, 4, '0:0:0:0:0:0:0:1', '2026-12-12 00:03:12');
INSERT INTO `student_learn_log` VALUES (39, 2, '71f2c4a8c2024558a1868635bf942bf0', 'f15faa34d5b44fa49e5e29270e0c96b7', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-12 00:03:16', '2026-12-12 00:03:20', 4, 0, 4, '0:0:0:0:0:0:0:1', '2026-12-12 00:03:22');
INSERT INTO `student_learn_log` VALUES (40, 2, '71f2c4a8c2024558a1868635bf942bf0', '451f826d77804e039de8e551f537f790', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-12 00:03:24', '2026-12-12 00:03:26', 2, 0, 4, '0:0:0:0:0:0:0:1', '2026-12-12 00:03:32');
INSERT INTO `student_learn_log` VALUES (41, 2, '71f2c4a8c2024558a1868635bf942bf0', 'dac4a948a2504db58c4ef89a2724b5f5', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-12 00:03:31', '2026-12-12 00:03:32', 1, 0, 1, '0:0:0:0:0:0:0:1', '2026-12-12 00:03:42');
INSERT INTO `student_learn_log` VALUES (42, 2, '71f2c4a8c2024558a1868635bf942bf0', '53715bc386b34a81904d184632c0487a', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-12 00:03:33', '2026-12-12 00:03:35', 2, 0, 2, '0:0:0:0:0:0:0:1', '2026-12-12 00:03:42');
INSERT INTO `student_learn_log` VALUES (43, 2, '71f2c4a8c2024558a1868635bf942bf0', '451f826d77804e039de8e551f537f790', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-12 00:19:24', '2026-12-12 00:19:26', 2, 0, 2, '0:0:0:0:0:0:0:1', '2026-12-12 00:19:33');
INSERT INTO `student_learn_log` VALUES (44, 2, '71f2c4a8c2024558a1868635bf942bf0', '451f826d77804e039de8e551f537f790', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-12 00:20:25', '2026-12-12 00:20:26', 1, 0, 2, '0:0:0:0:0:0:0:1', '2026-12-12 00:20:33');
INSERT INTO `student_learn_log` VALUES (45, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-12 00:20:32', '2026-12-12 00:20:33', 1, 671, 672, '0:0:0:0:0:0:0:1', '2026-12-12 00:20:43');
INSERT INTO `student_learn_log` VALUES (46, 2, '71f2c4a8c2024558a1868635bf942bf0', '451f826d77804e039de8e551f537f790', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-12 00:22:27', '2026-12-12 00:22:29', 2, 0, 2, '0:0:0:0:0:0:0:1', '2026-12-12 00:22:33');
INSERT INTO `student_learn_log` VALUES (47, 2, '71f2c4a8c2024558a1868635bf942bf0', 'f15faa34d5b44fa49e5e29270e0c96b7', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-12 00:22:29', '2026-12-12 00:22:30', 1, 0, 1, '0:0:0:0:0:0:0:1', '2026-12-12 00:22:33');
INSERT INTO `student_learn_log` VALUES (48, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-12 00:34:15', '2026-12-12 00:34:16', 1, 672, 674, '0:0:0:0:0:0:0:1', '2026-12-12 00:34:24');
INSERT INTO `student_learn_log` VALUES (49, 2, '0c9396beab3c409da6039438c9650d99', '66536774386d4d9da6b48f3191325b6f', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-12 00:35:04', '2026-12-12 00:35:05', 1, 189, 190, '0:0:0:0:0:0:0:1', '2026-12-12 00:35:14');
INSERT INTO `student_learn_log` VALUES (50, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-12 00:45:24', '2026-12-12 00:45:25', 1, 674, 675, '0:0:0:0:0:0:0:1', '2026-12-12 00:45:35');
INSERT INTO `student_learn_log` VALUES (51, 2, '71f2c4a8c2024558a1868635bf942bf0', '451f826d77804e039de8e551f537f790', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-14 01:01:35', '2026-12-14 01:01:37', 2, 0, 2, '0:0:0:0:0:0:0:1', '2026-12-14 01:01:38');
INSERT INTO `student_learn_log` VALUES (52, 2, '71f2c4a8c2024558a1868635bf942bf0', 'f15faa34d5b44fa49e5e29270e0c96b7', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-14 01:01:37', '2026-12-14 01:01:39', 2, 0, 2, '0:0:0:0:0:0:0:1', '2026-12-14 01:01:48');
INSERT INTO `student_learn_log` VALUES (53, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-14 01:06:29', '2026-12-14 01:06:39', 10, 675, 685, '0:0:0:0:0:0:0:1', '2026-12-14 01:06:48');
INSERT INTO `student_learn_log` VALUES (54, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-14 01:06:40', '2026-12-14 01:06:46', 6, 685, 691, '0:0:0:0:0:0:0:1', '2026-12-14 01:06:48');
INSERT INTO `student_learn_log` VALUES (55, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-14 01:16:19', '2026-12-14 01:16:21', 2, 691, 693, '0:0:0:0:0:0:0:1', '2026-12-14 01:16:27');
INSERT INTO `student_learn_log` VALUES (56, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-14 01:18:23', '2026-12-14 01:18:33', 10, 693, 703, '0:0:0:0:0:0:0:1', '2026-12-14 01:18:37');
INSERT INTO `student_learn_log` VALUES (57, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-14 01:18:33', '2026-12-14 01:18:43', 10, 703, 713, '0:0:0:0:0:0:0:1', '2026-12-14 01:18:47');
INSERT INTO `student_learn_log` VALUES (58, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-14 01:18:43', '2026-12-14 01:18:53', 10, 713, 723, '0:0:0:0:0:0:0:1', '2026-12-14 01:18:57');
INSERT INTO `student_learn_log` VALUES (59, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-14 01:18:53', '2026-12-14 01:19:03', 10, 723, 733, '0:0:0:0:0:0:0:1', '2026-12-14 01:19:07');
INSERT INTO `student_learn_log` VALUES (60, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-14 01:19:03', '2026-12-14 01:19:13', 10, 733, 743, '0:0:0:0:0:0:0:1', '2026-12-14 01:19:17');
INSERT INTO `student_learn_log` VALUES (61, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-14 01:19:14', '2026-12-14 01:19:23', 9, 743, 753, '0:0:0:0:0:0:0:1', '2026-12-14 01:19:28');
INSERT INTO `student_learn_log` VALUES (62, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-14 01:27:02', '2026-12-14 01:27:03', 1, 753, 754, '0:0:0:0:0:0:0:1', '2026-12-14 01:27:07');
INSERT INTO `student_learn_log` VALUES (63, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-14 01:36:15', '2026-12-14 01:36:17', 2, 754, 756, '0:0:0:0:0:0:0:1', '2026-12-14 01:36:17');
INSERT INTO `student_learn_log` VALUES (64, 2, '71f2c4a8c2024558a1868635bf942bf0', '451f826d77804e039de8e551f537f790', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-15 23:26:17', '2026-12-15 23:26:19', 2, 0, 2, '0:0:0:0:0:0:0:1', '2026-12-15 23:26:25');
INSERT INTO `student_learn_log` VALUES (65, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-19 01:00:34', '2026-12-19 01:00:35', 1, 756, 757, '0:0:0:0:0:0:0:1', '2026-12-19 01:00:42');
INSERT INTO `student_learn_log` VALUES (66, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-19 01:12:25', '2026-12-19 01:12:26', 1, 757, 758, '0:0:0:0:0:0:0:1', '2026-12-19 01:12:31');
INSERT INTO `student_learn_log` VALUES (67, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-19 01:12:58', '2026-12-19 01:12:59', 1, 758, 759, '0:0:0:0:0:0:0:1', '2026-12-19 01:13:02');
INSERT INTO `student_learn_log` VALUES (68, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-19 01:13:09', '2026-12-19 01:13:10', 1, 759, 760, '0:0:0:0:0:0:0:1', '2026-12-19 01:13:12');
INSERT INTO `student_learn_log` VALUES (69, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-24 19:12:10', '2026-12-24 19:12:11', 1, 760, 761, '0:0:0:0:0:0:0:1', '2026-12-24 19:12:17');
INSERT INTO `student_learn_log` VALUES (70, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-24 19:33:56', '2026-12-24 19:33:57', 1, 761, 762, '0:0:0:0:0:0:0:1', '2026-12-24 19:33:58');
INSERT INTO `student_learn_log` VALUES (71, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-24 19:34:24', '2026-12-24 19:34:26', 2, 762, 765, '0:0:0:0:0:0:0:1', '2026-12-24 19:34:28');
INSERT INTO `student_learn_log` VALUES (72, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-24 20:20:10', '2026-12-24 20:20:11', 1, 765, 766, '0:0:0:0:0:0:0:1', '2026-12-24 20:20:21');
INSERT INTO `student_learn_log` VALUES (73, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-24 20:25:52', '2026-12-24 20:25:53', 1, 766, 767, '0:0:0:0:0:0:0:1', '2026-12-24 20:26:01');
INSERT INTO `student_learn_log` VALUES (74, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-24 22:19:40', '2026-12-24 22:19:48', 8, 767, 775, '0:0:0:0:0:0:0:1', '2026-12-24 22:19:55');
INSERT INTO `student_learn_log` VALUES (75, 2, '16097b5eb9bf4743be271999eebabb08', '0efbc45ce6044204a2232d80e7552219', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-25 20:48:27', '2026-12-25 20:48:28', 1, 0, 1, '0:0:0:0:0:0:0:1', '2026-12-25 20:48:32');
INSERT INTO `student_learn_log` VALUES (76, 2, '16097b5eb9bf4743be271999eebabb08', '0efbc45ce6044204a2232d80e7552219', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-25 20:48:44', '2026-12-25 20:48:47', 3, 1, 4, '0:0:0:0:0:0:0:1', '2026-12-25 20:48:52');
INSERT INTO `student_learn_log` VALUES (77, 2, '803985cc4c114699b8fab6da32d5aec7', 'c6898517f2304add9e3c4adef3654194', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-25 20:49:27', '2026-12-25 20:49:30', 3, 0, 3, '0:0:0:0:0:0:0:1', '2026-12-25 20:49:32');
INSERT INTO `student_learn_log` VALUES (78, 2, '803985cc4c114699b8fab6da32d5aec7', 'c6898517f2304add9e3c4adef3654194', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-25 20:49:41', '2026-12-25 20:49:51', 10, 3, 13, '0:0:0:0:0:0:0:1', '2026-12-25 20:49:52');
INSERT INTO `student_learn_log` VALUES (79, 2, '803985cc4c114699b8fab6da32d5aec7', 'c6898517f2304add9e3c4adef3654194', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-25 20:49:51', '2026-12-25 20:50:01', 10, 13, 23, '0:0:0:0:0:0:0:1', '2026-12-25 20:50:02');
INSERT INTO `student_learn_log` VALUES (80, 2, '803985cc4c114699b8fab6da32d5aec7', 'c6898517f2304add9e3c4adef3654194', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-25 20:50:01', '2026-12-25 20:50:11', 10, 23, 33, '0:0:0:0:0:0:0:1', '2026-12-25 20:50:12');
INSERT INTO `student_learn_log` VALUES (81, 2, '803985cc4c114699b8fab6da32d5aec7', 'c6898517f2304add9e3c4adef3654194', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-25 20:50:11', '2026-12-25 20:50:21', 10, 33, 43, '0:0:0:0:0:0:0:1', '2026-12-25 20:50:22');
INSERT INTO `student_learn_log` VALUES (82, 2, '803985cc4c114699b8fab6da32d5aec7', 'c6898517f2304add9e3c4adef3654194', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-25 20:50:21', '2026-12-25 20:50:31', 10, 43, 53, '0:0:0:0:0:0:0:1', '2026-12-25 20:50:32');
INSERT INTO `student_learn_log` VALUES (83, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-25 20:51:06', '2026-12-25 20:51:07', 1, 775, 776, '0:0:0:0:0:0:0:1', '2026-12-25 20:51:12');
INSERT INTO `student_learn_log` VALUES (84, 2, '803985cc4c114699b8fab6da32d5aec7', '6204622ebd8b4adba748e5acf328cf37', 'd1b8477f69a94cd4a2b56296c915f909', 1, '2026-12-25 20:51:39', '2026-12-25 20:51:43', 4, 0, 4, '0:0:0:0:0:0:0:1', '2026-12-25 20:51:52');
INSERT INTO `student_learn_log` VALUES (85, 2, '803985cc4c114699b8fab6da32d5aec7', 'c6898517f2304add9e3c4adef3654194', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-25 20:54:24', '2026-12-25 20:54:34', 10, 53, 63, '0:0:0:0:0:0:0:1', '2026-12-25 20:54:43');
INSERT INTO `student_learn_log` VALUES (86, 2, '803985cc4c114699b8fab6da32d5aec7', 'c6898517f2304add9e3c4adef3654194', '8bc6e15907e34ffe81da6619bb807097', 1, '2026-12-25 20:54:34', '2026-12-25 20:54:44', 10, 63, 73, '0:0:0:0:0:0:0:1', '2026-12-25 20:54:53');

-- ----------------------------
-- Table structure for student_lesson_progress
-- ----------------------------
DROP TABLE IF EXISTS `student_lesson_progress`;
CREATE TABLE `student_lesson_progress`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `student_id` bigint(20) NOT NULL COMMENT '学生ID（student.user_id）',
  `course_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课程ID（course_info.course_id，冗余便于课程维度聚合）',
  `lesson_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课时ID（course_lesson.lesson_id）',
  `progress` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT '课时进度百分比：0.00-100.00',
  `learn_seconds` int(11) NOT NULL DEFAULT 0 COMMENT '该课时累计学习时长（秒）',
  `duration` int(11) NOT NULL DEFAULT 0 COMMENT '视频总时长（秒），用于进度计算与续播',
  `last_position` int(11) NOT NULL DEFAULT 0 COMMENT '视频最后播放位置（秒），前端按课时续播',
  `completed` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否学完：1是 0否',
  `start_time` datetime(0) NULL DEFAULT NULL COMMENT '首次学习时间',
  `last_study_time` datetime(0) NULL DEFAULT NULL COMMENT '最近学习时间',
  `finish_time` datetime(0) NULL DEFAULT NULL COMMENT '学完时间',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_slp_student_lesson`(`student_id`, `lesson_id`) USING BTREE,
  INDEX `idx_slp_student_course`(`student_id`, `course_id`) USING BTREE,
  INDEX `idx_slp_course`(`course_id`) USING BTREE,
  INDEX `idx_slp_lesson`(`lesson_id`) USING BTREE,
  CONSTRAINT `fk_slp_course` FOREIGN KEY (`course_id`) REFERENCES `course_info` (`course_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_slp_lesson` FOREIGN KEY (`lesson_id`) REFERENCES `course_lesson` (`lesson_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_slp_student` FOREIGN KEY (`student_id`) REFERENCES `student` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 85 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生课时学习进度表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of student_lesson_progress
-- ----------------------------
INSERT INTO `student_lesson_progress` VALUES (1, 2, '0c9396beab3c409da6039438c9650d99', 'd497b8a6d2884d0f88920bc39f2af923', 60.00, 289, 1290, 776, 0, '2026-12-11 22:21:51', '2026-12-25 20:51:07', NULL, '2026-12-11 22:22:07', '2026-12-25 20:51:12');
INSERT INTO `student_lesson_progress` VALUES (20, 2, '0c9396beab3c409da6039438c9650d99', '72aebf5d76e94966aa4602068290a39d', 100.00, 8, 4, 4, 1, '2026-12-11 22:41:29', '2026-12-11 23:17:30', '2026-12-11 22:42:02', '2026-12-11 22:41:38', '2026-12-11 23:17:39');
INSERT INTO `student_lesson_progress` VALUES (21, 2, '0c9396beab3c409da6039438c9650d99', '66536774386d4d9da6b48f3191325b6f', 15.00, 10, 1290, 190, 0, '2026-12-11 22:41:56', '2026-12-12 00:35:05', NULL, '2026-12-11 22:41:58', '2026-12-12 00:35:48');
INSERT INTO `student_lesson_progress` VALUES (30, 2, '0c9396beab3c409da6039438c9650d99', 'b74d2f742fa04b889558adcb106788c7', 0.00, 2, 1290, 2, 0, '2026-12-11 23:17:37', '2026-12-11 23:17:39', NULL, '2026-12-11 23:17:39', '2026-12-11 23:17:39');
INSERT INTO `student_lesson_progress` VALUES (33, 2, '71f2c4a8c2024558a1868635bf942bf0', '451f826d77804e039de8e551f537f790', 100.00, 18, 4, 4, 1, '2026-12-11 23:19:01', '2026-12-15 23:26:19', '2026-12-11 23:19:04', '2026-12-11 23:19:09', '2026-12-15 23:26:25');
INSERT INTO `student_lesson_progress` VALUES (35, 2, '71f2c4a8c2024558a1868635bf942bf0', 'dac4a948a2504db58c4ef89a2724b5f5', 100.00, 5, 4, 4, 1, '2026-12-11 23:54:05', '2026-12-12 00:03:32', '2026-12-11 23:54:09', '2026-12-11 23:54:12', '2026-12-12 00:03:42');
INSERT INTO `student_lesson_progress` VALUES (36, 2, '71f2c4a8c2024558a1868635bf942bf0', '53715bc386b34a81904d184632c0487a', 100.00, 6, 4, 4, 1, '2026-12-12 00:02:23', '2026-12-12 00:03:35', '2026-12-12 00:03:07', '2026-12-12 00:02:32', '2026-12-12 00:03:42');
INSERT INTO `student_lesson_progress` VALUES (38, 2, '71f2c4a8c2024558a1868635bf942bf0', 'f15faa34d5b44fa49e5e29270e0c96b7', 100.00, 7, 4, 4, 1, '2026-12-12 00:03:16', '2026-12-14 01:01:39', '2026-12-12 00:03:20', '2026-12-12 00:03:22', '2026-12-14 01:01:48');
INSERT INTO `student_lesson_progress` VALUES (73, 2, '16097b5eb9bf4743be271999eebabb08', '0efbc45ce6044204a2232d80e7552219', 100.00, 4, 4, 4, 1, '2026-12-25 20:48:27', '2026-12-25 20:48:47', '2026-12-25 20:48:47', '2026-12-25 20:48:32', '2026-12-25 20:48:52');
INSERT INTO `student_lesson_progress` VALUES (75, 2, '803985cc4c114699b8fab6da32d5aec7', 'c6898517f2304add9e3c4adef3654194', 6.00, 73, 1290, 73, 0, '2026-12-25 20:49:27', '2026-12-25 20:54:44', NULL, '2026-12-25 20:49:32', '2026-12-25 20:54:53');
INSERT INTO `student_lesson_progress` VALUES (82, 2, '803985cc4c114699b8fab6da32d5aec7', '6204622ebd8b4adba748e5acf328cf37', 100.00, 4, 4, 4, 1, '2026-12-25 20:51:39', '2026-12-25 20:51:43', '2026-12-25 20:51:43', '2026-12-25 20:51:52', '2026-12-25 20:51:52');

-- ----------------------------
-- Table structure for student_study_plan
-- ----------------------------
DROP TABLE IF EXISTS `student_study_plan`;
CREATE TABLE `student_study_plan`  (
  `plan_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '计划ID',
  `student_id` bigint(20) NOT NULL COMMENT '学生ID（student.user_id）',
  `course_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课程ID（course_info.course_id）',
  `chapter_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '章节ID（course_chapter.chapter_id）；NULL 表示课程级计划',
  `plan_date` date NOT NULL COMMENT '计划学习日期',
  `start_time` datetime(0) NOT NULL COMMENT '计划开始时间',
  `end_time` datetime(0) NOT NULL COMMENT '计划结束时间',
  `priority` tinyint(4) NOT NULL DEFAULT 2 COMMENT '优先级：1高 2普通 3低',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '计划备注',
  `completed` tinyint(4) NOT NULL DEFAULT 0 COMMENT '完成状态：1已完成 0未完成',
  `finish_time` datetime(0) NULL DEFAULT NULL COMMENT '完成时间',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`plan_id`) USING BTREE,
  INDEX `idx_plan_student_date`(`student_id`, `plan_date`, `start_time`) USING BTREE,
  INDEX `idx_plan_course`(`course_id`) USING BTREE,
  INDEX `idx_plan_chapter`(`chapter_id`) USING BTREE,
  CONSTRAINT `fk_study_plan_chapter` FOREIGN KEY (`chapter_id`) REFERENCES `course_chapter` (`chapter_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_study_plan_course` FOREIGN KEY (`course_id`) REFERENCES `course_info` (`course_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_study_plan_student` FOREIGN KEY (`student_id`) REFERENCES `student` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生学习计划表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of student_study_plan
-- ----------------------------
INSERT INTO `student_study_plan` VALUES (3, 2, '0c9396beab3c409da6039438c9650d99', '3f4c3bc0707944328331c221031c7676', '2026-12-24', '2026-12-24 22:52:00', '2026-12-24 23:52:00', 2, NULL, 1, '2026-12-24 21:53:42', '2026-12-24 21:52:57', '2026-12-24 21:53:42');
INSERT INTO `student_study_plan` VALUES (4, 2, '0c9396beab3c409da6039438c9650d99', '0ed1c22e8ba643b6b25d3b2ca29282c8', '2026-12-25', '2026-12-25 00:53:00', '2026-12-25 23:53:00', 1, NULL, 1, '2026-12-25 20:41:32', '2026-12-24 21:53:19', '2026-12-25 20:41:31');
INSERT INTO `student_study_plan` VALUES (5, 2, '71f2c4a8c2024558a1868635bf942bf0', '62f76c48431847c6b9554efa171d52cd', '2026-12-24', '2026-12-24 17:53:00', '2026-12-24 18:53:00', 1, NULL, 1, '2026-12-24 21:54:31', '2026-12-24 21:54:04', '2026-12-24 21:54:31');
INSERT INTO `student_study_plan` VALUES (6, 2, '0c9396beab3c409da6039438c9650d99', '3f4c3bc0707944328331c221031c7676', '2026-12-24', '2026-12-24 21:56:00', '2026-12-24 22:56:00', 2, '3233', 1, '2026-12-24 21:57:10', '2026-12-24 21:57:04', '2026-12-24 21:57:10');
INSERT INTO `student_study_plan` VALUES (7, 2, '0c9396beab3c409da6039438c9650d99', '0ed1c22e8ba643b6b25d3b2ca29282c8', '2026-12-25', '2026-12-25 20:53:00', '2026-12-25 22:53:00', 2, NULL, 0, NULL, '2026-12-25 20:53:27', '2026-12-25 20:53:27');

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`  (
  `menu_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `parent_id` bigint(20) NOT NULL DEFAULT 0 COMMENT '父级菜单ID，0为顶级',
  `menu_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '菜单名称',
  `path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '前端路由路径',
  `permission_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '权限编码（菜单/按钮对应后端权限注释解值）',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1正常 0停用',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`menu_id`) USING BTREE,
  INDEX `idx_menu_parent`(`parent_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 503 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '菜单权限表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu` VALUES (1, 0, '首页', NULL, NULL, 1, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');
INSERT INTO `sys_menu` VALUES (2, 0, '基础数据', NULL, NULL, 2, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');
INSERT INTO `sys_menu` VALUES (3, 0, '资源中心', NULL, NULL, 3, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');
INSERT INTO `sys_menu` VALUES (4, 0, '教学业务', NULL, NULL, 4, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');
INSERT INTO `sys_menu` VALUES (5, 0, '系统管理', NULL, NULL, 5, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');
INSERT INTO `sys_menu` VALUES (101, 1, '数据看板', '/home/dashboard', 'homeDashboard', 1, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');
INSERT INTO `sys_menu` VALUES (201, 2, '院系管理', '/base-data/department', 'baseDepartment', 1, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');
INSERT INTO `sys_menu` VALUES (202, 2, '专业管理', '/base-data/major', 'baseMajor', 2, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');
INSERT INTO `sys_menu` VALUES (203, 2, '班级管理', '/base-data/class', 'baseClass', 3, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');
INSERT INTO `sys_menu` VALUES (204, 2, '学生管理', '/base-data/student', 'baseStudent', 4, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');
INSERT INTO `sys_menu` VALUES (205, 2, '教师管理', '/base-data/teacher', 'baseTeacher', 5, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');
INSERT INTO `sys_menu` VALUES (301, 3, '资源管理', '/resource-center/resource', 'resourceManage', 1, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');
INSERT INTO `sys_menu` VALUES (401, 4, '课程管理', '/teach-business/course', 'teachCourse', 1, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');
INSERT INTO `sys_menu` VALUES (402, 4, '习题管理', '/teach-business/exercise', 'teachExercise', 2, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');
INSERT INTO `sys_menu` VALUES (403, 4, '试卷管理', '/teach-business/paper', 'teachPaper', 3, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');
INSERT INTO `sys_menu` VALUES (404, 4, '考试管理', '/teach-business/exam', 'teachExam', 4, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');
INSERT INTO `sys_menu` VALUES (501, 5, '公告管理', '/system-manage/announcement', 'systemAnnouncement', 1, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');
INSERT INTO `sys_menu` VALUES (502, 5, '权限管理', '/system-manage/permission', 'systemPermission', 2, 1, '2026-11-22 22:31:03', '2026-11-22 22:31:03');

-- ----------------------------
-- Table structure for sys_notice
-- ----------------------------
DROP TABLE IF EXISTS `sys_notice`;
CREATE TABLE `sys_notice`  (
  `notice_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '公告ID(UUID)',
  `notice_title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '公告标题',
  `notice_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '公告正文（富文本）',
  `publish_scope` tinyint(4) NOT NULL DEFAULT 1 COMMENT '发布范围：1全部用户 2学生 3指定班级 4指定专业',
  `target_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '1' COMMENT '发布目标ID 班级ID,专业ID',
  `publisher_id` bigint(20) NOT NULL COMMENT '发布人ID（sys_user.user_id）',
  `publish_time` datetime(0) NULL DEFAULT NULL COMMENT '发布时间，为空表示未发布',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '状态：1已发布 0未发布',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`notice_id`) USING BTREE,
  INDEX `idx_notice_scope`(`publish_scope`) USING BTREE,
  INDEX `idx_notice_status`(`status`, `publish_time`) USING BTREE,
  INDEX `idx_notice_publisher`(`publisher_id`) USING BTREE,
  CONSTRAINT `fk_notice_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统公告表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_notice
-- ----------------------------
INSERT INTO `sys_notice` VALUES ('9cf3f24f53824167afbf1370a2198725', '测试', '测试', 3, '2,1', 3, '2026-12-25 20:35:00', 1, '2026-11-22 22:11:42', '2026-12-25 20:35:00');

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_type` tinyint(4) NOT NULL COMMENT '角色类型：1管理员 2教师 3学生',
  `menu_id` bigint(20) NOT NULL COMMENT '菜单ID（sys_menu.menu_id）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_menu`(`role_type`, `menu_id`) USING BTREE,
  INDEX `idx_rm_menu`(`menu_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 133 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色-菜单关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
INSERT INTO `sys_role_menu` VALUES (1, 1, 1, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (2, 1, 2, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (3, 1, 3, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (4, 1, 4, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (5, 1, 5, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (6, 1, 101, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (7, 1, 201, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (8, 1, 202, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (9, 1, 203, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (10, 1, 204, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (11, 1, 205, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (12, 1, 301, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (13, 1, 401, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (14, 1, 402, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (15, 1, 403, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (16, 1, 404, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (17, 1, 501, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (18, 1, 502, '2026-11-22 22:31:03');
INSERT INTO `sys_role_menu` VALUES (122, 2, 1, '2026-11-28 22:26:33');
INSERT INTO `sys_role_menu` VALUES (123, 2, 101, '2026-11-28 22:26:33');
INSERT INTO `sys_role_menu` VALUES (124, 2, 3, '2026-11-28 22:26:33');
INSERT INTO `sys_role_menu` VALUES (125, 2, 301, '2026-11-28 22:26:33');
INSERT INTO `sys_role_menu` VALUES (126, 2, 4, '2026-11-28 22:26:33');
INSERT INTO `sys_role_menu` VALUES (127, 2, 401, '2026-11-28 22:26:33');
INSERT INTO `sys_role_menu` VALUES (128, 2, 402, '2026-11-28 22:26:33');
INSERT INTO `sys_role_menu` VALUES (129, 2, 403, '2026-11-28 22:26:33');
INSERT INTO `sys_role_menu` VALUES (130, 2, 404, '2026-11-28 22:26:33');
INSERT INTO `sys_role_menu` VALUES (131, 2, 5, '2026-11-28 22:26:33');
INSERT INTO `sys_role_menu` VALUES (132, 2, 501, '2026-11-28 22:26:33');

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录账号',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录密码（加密存储）',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '真实姓名',
  `role_type` tinyint(4) NOT NULL COMMENT '角色类型：1管理员 2教师 3学生',
  `gender` tinyint(4) NOT NULL DEFAULT 0 COMMENT '性别：1男 2女 0未知',
  `class_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学生所属班级ID，老师所属班级多个ID用逗号隔开',
  `department_id` int(11) NULL DEFAULT NULL COMMENT '教师所属院系ID（仅teacher角色使用，student通过班级可推导院系）',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像地址',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1正常 0停用',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `uk_user_username`(`username`) USING BTREE,
  UNIQUE INDEX `uk_phone`(`phone`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表（管理员/教师/学生共用）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, '2322420882', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '管理员', 1, 1, '1', NULL, '13125214254', 'fengyue648@gmail.com', '1282ae1445b44da7bb2986cc4ca97bc5.jpg', 1, '2026-11-06 16:44:38', '2026-12-25 21:12:25');
INSERT INTO `sys_user` VALUES (2, '2322420881', 'ef797c8118f02dfb649607dd5d3f8c7623048c9c063d532cc95c5ed7a898a64f', '冯越', 3, 1, '1', NULL, '13125214253', '', '2729f57bbdc8462e877ccbfbf9b7095e.jpg', 1, '2026-11-07 04:01:25', '2026-12-25 21:11:23');
INSERT INTO `sys_user` VALUES (3, '2322520882', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '越老师', 2, 1, '1,2', 3, '13125214257', '', NULL, 1, '2026-11-08 10:13:09', '2026-11-20 20:33:22');
INSERT INTO `sys_user` VALUES (4, '655312770', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '冯老师', 2, 1, NULL, 1, '', '', '9064945f2eab41cca5a0682a2e902277.jpg', 1, '2026-11-22 23:21:08', '2026-12-25 21:13:39');
INSERT INTO `sys_user` VALUES (6, '12345678', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '高人', 3, 1, '1', NULL, '13133712011', '', NULL, 1, '2026-11-29 11:42:56', '2026-12-24 19:14:35');

-- ----------------------------
-- Table structure for teacher
-- ----------------------------
DROP TABLE IF EXISTS `teacher`;
CREATE TABLE `teacher`  (
  `user_id` bigint(20) NOT NULL COMMENT '关联用户ID（sys_user.user_id，role_type=2）',
  `teacher_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '工号',
  `department_id` bigint(20) NULL DEFAULT NULL COMMENT '所属院系ID',
  `title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '职称，如教授/副教授',
  `entry_date` date NULL DEFAULT NULL COMMENT '入职日期',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `uk_teacher_no`(`teacher_no`) USING BTREE,
  INDEX `idx_teacher_department`(`department_id`) USING BTREE,
  CONSTRAINT `fk_teacher_department` FOREIGN KEY (`department_id`) REFERENCES `department` (`department_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_teacher_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '教师信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of teacher
-- ----------------------------
INSERT INTO `teacher` VALUES (3, '001', 3, '', NULL, '2026-11-08 10:13:09', '2026-11-08 10:13:09');
INSERT INTO `teacher` VALUES (4, '002', 1, '', NULL, '2026-11-22 23:21:08', '2026-11-22 23:21:08');

-- ----------------------------
-- Table structure for teacher_class
-- ----------------------------
DROP TABLE IF EXISTS `teacher_class`;
CREATE TABLE `teacher_class`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `teacher_id` bigint(20) NOT NULL COMMENT '教师ID（sys_user.user_id，role_type=2）',
  `class_id` bigint(20) NOT NULL COMMENT '班级ID（class_info.class_id）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_teacher_class`(`teacher_id`, `class_id`) USING BTREE,
  INDEX `idx_tc_class`(`class_id`) USING BTREE,
  CONSTRAINT `fk_tc_class` FOREIGN KEY (`class_id`) REFERENCES `class_info` (`class_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_tc_teacher` FOREIGN KEY (`teacher_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '教师-班级关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of teacher_class
-- ----------------------------
INSERT INTO `teacher_class` VALUES (1, 3, 1, '2026-11-08 10:13:09');
INSERT INTO `teacher_class` VALUES (2, 3, 2, '2026-11-08 10:13:09');

-- ----------------------------
-- Table structure for teacher_department
-- ----------------------------
DROP TABLE IF EXISTS `teacher_department`;
CREATE TABLE `teacher_department`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `teacher_id` bigint(20) NOT NULL COMMENT '教师ID（sys_user.user_id，role_type=2）',
  `department_id` bigint(20) NOT NULL COMMENT '院系ID（department.department_id）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_teacher_department`(`teacher_id`, `department_id`) USING BTREE,
  INDEX `idx_td_department`(`department_id`) USING BTREE,
  CONSTRAINT `fk_td_department` FOREIGN KEY (`department_id`) REFERENCES `department` (`department_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_td_teacher` FOREIGN KEY (`teacher_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '教师-院系关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of teacher_department
-- ----------------------------
INSERT INTO `teacher_department` VALUES (1, 3, 3, '2026-11-08 10:13:09');
INSERT INTO `teacher_department` VALUES (2, 3, 1, '2026-11-08 10:13:09');
INSERT INTO `teacher_department` VALUES (3, 4, 1, '2026-11-22 23:21:08');

SET FOREIGN_KEY_CHECKS = 1;
