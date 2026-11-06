-- ============================================================
-- Smart Campus 基础数据表结构
-- 模块：院系管理 / 专业管理 / 班级管理 / 学生管理 / 老师管理
-- MySQL 8 / InnoDB / utf8mb4
-- 公共字段约定：status 1正常 0停用；create_time / update_time
-- ============================================================

-- 1. 用户表（管理员/教师/学生共用，role_type 区分）
CREATE TABLE `sys_user` (
  `user_id`      BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username`     VARCHAR(50)  NOT NULL COMMENT '登录账号',
  `password`     VARCHAR(100) NOT NULL COMMENT '登录密码（加密存储）',
  `real_name`    VARCHAR(50)  NOT NULL COMMENT '真实姓名',
  `role_type`    TINYINT      NOT NULL COMMENT '角色类型：1管理员 2教师 3学生',
  `gender`       TINYINT      NOT NULL DEFAULT 0 COMMENT '性别：1男 2女 0未知',
  `class_id`     VARCHAR(100)          DEFAULT NULL COMMENT '学生所属班级ID，老师所属班级多个ID用逗号隔开',
  `department_id` INT         DEFAULT NULL COMMENT '教师所属院系ID（仅teacher角色使用，student通过班级可推导院系）',
  `phone`        VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  `email`        VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `avatar`       VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
  `status`       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1正常 0停用',
  `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表（管理员/教师/学生共用）';

-- 2. 院系表
CREATE TABLE `department` (
  `department_id`   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '院系ID',
  `department_code` VARCHAR(50)  NOT NULL COMMENT '院系编码',
  `department_name` VARCHAR(100) NOT NULL COMMENT '院系名称',
  `manager`         VARCHAR(50)  DEFAULT NULL COMMENT '负责人',
  `sort`            INT          NOT NULL DEFAULT 0 COMMENT '排序',
  `remark`          VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `status`          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1正常 0停用',
  `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`department_id`),
  UNIQUE KEY `uk_department_code` (`department_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='院系表';

-- 3. 专业表（归属院系）
CREATE TABLE `major` (
  `major_id`      BIGINT       NOT NULL AUTO_INCREMENT COMMENT '专业ID',
  `major_code`    VARCHAR(50)  NOT NULL COMMENT '专业编码',
  `major_name`    VARCHAR(100) NOT NULL COMMENT '专业名称',
  `department_id` BIGINT       NOT NULL COMMENT '所属院系ID',
  `sort`          INT          NOT NULL DEFAULT 0 COMMENT '排序',
  `remark`        VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1正常 0停用',
  `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`major_id`),
  UNIQUE KEY `uk_major_code` (`major_code`),
  KEY `idx_major_department` (`department_id`),
  CONSTRAINT `fk_major_department` FOREIGN KEY (`department_id`) REFERENCES `department` (`department_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='专业表';

-- 4. 班级表（归属专业/院系；class 为 MySQL 关键字，表名用 class_info）
CREATE TABLE `class_info` (
  `class_id`        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '班级ID',
  `class_code`      VARCHAR(50)  NOT NULL COMMENT '班级编码',
  `class_name`      VARCHAR(100) NOT NULL COMMENT '班级名称',
  `major_id`        BIGINT       NOT NULL COMMENT '所属专业ID',
  `department_id`   BIGINT       NOT NULL COMMENT '所属院系ID（冗余，便于按院系直接筛选）',
  `grade`           VARCHAR(10)  NOT NULL COMMENT '年级，如 2023',
  `head_teacher_id` BIGINT       DEFAULT NULL COMMENT '班主任（sys_user.user_id，角色=教师）',
  `monitor_id`      BIGINT       DEFAULT NULL COMMENT '班长（sys_user.user_id，角色=学生）',
  `sort`            INT          NOT NULL DEFAULT 0 COMMENT '排序',
  `remark`          VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `status`          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1正常 0停用',
  `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`class_id`),
  UNIQUE KEY `uk_class_code` (`class_code`),
  KEY `idx_class_major` (`major_id`),
  KEY `idx_class_department` (`department_id`),
  KEY `idx_class_head_teacher` (`head_teacher_id`),
  CONSTRAINT `fk_class_major` FOREIGN KEY (`major_id`) REFERENCES `major` (`major_id`),
  CONSTRAINT `fk_class_department` FOREIGN KEY (`department_id`) REFERENCES `department` (`department_id`),
  CONSTRAINT `fk_class_head_teacher` FOREIGN KEY (`head_teacher_id`) REFERENCES `sys_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='班级表';

-- 5. 教师信息表（一对一关联用户表，user_id 即主键，角色=教师）
CREATE TABLE `teacher` (
  `user_id`       BIGINT       NOT NULL COMMENT '关联用户ID（sys_user.user_id，role_type=2）',
  `teacher_no`    VARCHAR(50)  NOT NULL COMMENT '工号',
  `department_id` BIGINT       DEFAULT NULL COMMENT '所属院系ID',
  `title`         VARCHAR(50)  DEFAULT NULL COMMENT '职称，如教授/副教授',
  `entry_date`    DATE         DEFAULT NULL COMMENT '入职日期',
  `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_teacher_no` (`teacher_no`),
  KEY `idx_teacher_department` (`department_id`),
  CONSTRAINT `fk_teacher_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`),
  CONSTRAINT `fk_teacher_department` FOREIGN KEY (`department_id`) REFERENCES `department` (`department_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='教师信息表';

-- 6. 学生信息表（一对一关联用户表，user_id 即主键，角色=学生）
CREATE TABLE `student` (
  `user_id`        BIGINT      NOT NULL COMMENT '关联用户ID（sys_user.user_id，role_type=3）',
  `student_no`     VARCHAR(50) NOT NULL COMMENT '学号',
  `class_id`       BIGINT      NOT NULL COMMENT '所属班级ID（主修班级）',
  `admission_year` VARCHAR(10) DEFAULT NULL COMMENT '入学年份，如 2023',
  `create_time`    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_student_no` (`student_no`),
  KEY `idx_student_class` (`class_id`),
  CONSTRAINT `fk_student_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`),
  CONSTRAINT `fk_student_class` FOREIGN KEY (`class_id`) REFERENCES `class_info` (`class_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='学生信息表';

-- 7. 教师-班级关联表（多对多：一个老师隶属多个班级，一个班级可有多位老师）
CREATE TABLE `teacher_class` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
  `teacher_id`  BIGINT   NOT NULL COMMENT '教师ID（sys_user.user_id，role_type=2）',
  `class_id`    BIGINT   NOT NULL COMMENT '班级ID（class_info.class_id）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_teacher_class` (`teacher_id`, `class_id`),
  KEY `idx_tc_class` (`class_id`),
  CONSTRAINT `fk_tc_teacher` FOREIGN KEY (`teacher_id`) REFERENCES `sys_user` (`user_id`),
  CONSTRAINT `fk_tc_class` FOREIGN KEY (`class_id`) REFERENCES `class_info` (`class_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='教师-班级关联表';
