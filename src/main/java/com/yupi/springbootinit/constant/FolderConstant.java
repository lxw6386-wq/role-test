package com.yupi.springbootinit.constant;

/**
 * 资产目录相关常量
 *
 * @author LIANGXUANWEI
 */
public interface FolderConstant {

    /**
     * 根目录的父ID（顶级目录）
     */
    long ROOT_PARENT_ID = 0L;

    /**
     * "未分类"虚拟目录ID（资产未挂任何目录时 rel 表 folder_id = 0）
     */
    long UNCLASSIFIED_FOLDER_ID = 0L;

    /**
     * 目录最大层级（需求：目录最多支持创建三级）
     */
    int MAX_LEVEL = 3;

    /**
     * 资产类型：MODEL-模型, TABLE-物理表, METRIC-指标
     */
    java.util.Set<String> RESOURCE_TYPES =
            new java.util.HashSet<>(java.util.Arrays.asList("MODEL", "TABLE", "METRIC"));
}
