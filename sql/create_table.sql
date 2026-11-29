-- 数据库初始化
-- @author <a href="https://github.com/liyupi">程序员鱼皮</a>
-- @from <a href="https://yupi.icu">编程导航知识星球</a>

-- 创建库
create database if not exists my_db;

-- 切换库
use my_db;

-- 示例表
create table if not exists demo
(
    id         bigint auto_increment comment 'id' primary key,
    title      varchar(512)                       null comment '标题',
    content    text                               null comment '内容',
    createTime datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete   tinyint  default 0                 not null comment '是否删除'
) comment '示例表' collate = utf8mb4_unicode_ci;

-- 空间目录表（支持3层目录树）
CREATE TABLE IF NOT EXISTS `portal_folder` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` VARCHAR(128) NOT NULL COMMENT '目录名称',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父目录ID，0为根目录',
    `level` TINYINT DEFAULT 1 COMMENT '层级：1-3级',
    `space_code` VARCHAR(64) NOT NULL COMMENT '所属空间编码',
    `sort` INT DEFAULT 0 COMMENT '排序字段',
    `created_by` VARCHAR(100) DEFAULT NULL COMMENT '创建人',
    `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by` VARCHAR(100) DEFAULT NULL COMMENT '修改人',
    `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    INDEX `idx_space_parent` (`space_code`, `parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='空间目录树表';

-- 资产-目录关联映射表（本地索引，用于管理全部分类外的自定义分类）
-- 用于解决：接口查出的外部资产(resource_id+type) 挂在本地哪个目录(folder_id)下
CREATE TABLE IF NOT EXISTS `portal_asset_folder_rel` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `folder_id` BIGINT NOT NULL COMMENT '本地目录ID',
    `resource_id` VARCHAR(100) NOT NULL COMMENT '外部资产ID',
    `resource_type` VARCHAR(64) NOT NULL COMMENT '资产类型：MODEL-模型, TABLE-物理表, METRIC-指标',
    `resource_name` VARCHAR(255) NOT NULL COMMENT '资产名称（冗余存储方便展示）',
    `space_code` VARCHAR(64) NOT NULL COMMENT '空间编码',
    `created_by` VARCHAR(100) DEFAULT NULL COMMENT '创建人',
    `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_asset_folder` (`folder_id`, `resource_type`, `resource_id`),
    INDEX `idx_resource_lookup` (`resource_type`, `resource_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资产-目录关联映射表';

-- 空间角色表（增加类型区分与父子关系）
CREATE TABLE IF NOT EXISTS `portal_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` VARCHAR(128) NOT NULL COMMENT '角色名称',
    `role_code` VARCHAR(100) DEFAULT NULL COMMENT '角色编码',
    `type` TINYINT NOT NULL DEFAULT 2 COMMENT '角色类型：1-管理角色, 2-查看角色',
    `parent_role_id` BIGINT DEFAULT 0 COMMENT '父角色ID（用于分级管理与权限向下委派）',
    `space_code` VARCHAR(64) NOT NULL COMMENT '所属空间编码',
    `folder_id` BIGINT DEFAULT 0 COMMENT '所属目录ID',
    `description` VARCHAR(256) DEFAULT NULL COMMENT '角色描述',
    `created_by` VARCHAR(100) DEFAULT NULL COMMENT '创建人',
    `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by` VARCHAR(100) DEFAULT NULL COMMENT '修改人',
    `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_space_folder_role_name` (`space_code`, `folder_id`, `name`),
    INDEX `idx_parent_role` (`parent_role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='空间角色表';

-- 角色与资源关联授权表（支持具体资产或整个目录的授权）
CREATE TABLE IF NOT EXISTS `portal_role_resource` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_id` BIGINT NOT NULL COMMENT '本地角色ID',
    `space_code` VARCHAR(64) NOT NULL COMMENT '空间编码',
    `resource_type` VARCHAR(64) NOT NULL COMMENT '资源类型：MODEL/TABLE/METRIC/FOLDER',
    `resource_id` VARCHAR(100) NOT NULL COMMENT '资源ID（若是FOLDER存目录ID，若是资产存外部ID）',
    `resource_name` VARCHAR(255) NOT NULL COMMENT '资源名称（本地展示用）',
    `created_by` VARCHAR(100) DEFAULT NULL COMMENT '创建人',
    `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by` VARCHAR(100) DEFAULT NULL COMMENT '修改人',
    `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_resource` (`role_id`, `resource_type`, `resource_id`),
    INDEX `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色与资源(资产/目录)授权关系表';
