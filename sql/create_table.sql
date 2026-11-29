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

-- 资产目录树表（支持3层目录树）
-- 注意：生产库已有 portal_folder（角色文件夹表，portal_role.folder_id 关联），与本表无关；
-- 若沿用 portal_folder 同名建表，CREATE TABLE IF NOT EXISTS 会因表已存在静默跳过，
-- 导致 level/parent_id 等新结构建不出来，故资产目录树命名为 portal_asset_folder
CREATE TABLE IF NOT EXISTS `portal_asset_folder` (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资产目录树表';

-- 资产-目录归属表（本地登记表：一个资产只能挂一个目录）
-- 用于解决：接口查出的外部资产(resource_id+type) 挂在本地哪个目录(folder_id)下
-- 约定：仅登记"已挂入自定义目录"的资产，每个资产最多一行；
--      拖入目录 = INSERT；换目录 = UPDATE folder_id；移出目录 = DELETE；
--      "全部分类"与"未分类"不落表（未分类 = 无本表记录，前端用外部全量数据做差集）；
--      folder_id 不存 0（单归属由唯一键 uk_space_asset 在数据库层兜底）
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
    UNIQUE KEY `uk_space_asset` (`space_code`, `resource_type`, `resource_id`),
    INDEX `idx_folder` (`folder_id`),
    INDEX `idx_resource_lookup` (`resource_type`, `resource_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资产-目录归属表';

-- 空间角色表（增加类型区分与父子关系）
CREATE TABLE IF NOT EXISTS `portal_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` VARCHAR(128) NOT NULL COMMENT '角色名称',
    `role_code` VARCHAR(100) DEFAULT NULL COMMENT '角色编码',
    `type` TINYINT NOT NULL DEFAULT 2 COMMENT '角色类型：1-管理角色, 2-查看角色',
    `parent_role_id` BIGINT DEFAULT 0 COMMENT '父角色ID（用于分级管理与权限向下委派）',
    `space_code` VARCHAR(64) NOT NULL COMMENT '所属空间编码',
    `folder_id` BIGINT DEFAULT 0 COMMENT '所属角色文件夹ID（关联生产已有 portal_folder 角色文件夹表，注意不是资产目录树 portal_asset_folder）',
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
    `resource_type` VARCHAR(64) NOT NULL COMMENT '资源类型：MODEL/TABLE/METRIC（快照式授权，选目录时逐资产插入）；FOLDER为整目录动态授权，预留暂不使用',
    `resource_id` VARCHAR(100) NOT NULL COMMENT '资源ID（若是FOLDER存portal_asset_folder.id，若是资产存外部ID）',
    `resource_name` VARCHAR(255) NOT NULL COMMENT '资源名称（本地展示用）',
    `created_by` VARCHAR(100) DEFAULT NULL COMMENT '创建人',
    `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_by` VARCHAR(100) DEFAULT NULL COMMENT '修改人',
    `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_resource` (`role_id`, `resource_type`, `resource_id`),
    INDEX `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色与资源(资产/目录)授权关系表';
