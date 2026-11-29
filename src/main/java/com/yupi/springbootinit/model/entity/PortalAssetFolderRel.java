package com.yupi.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 资产-目录归属实体（对应表 portal_asset_folder_rel）
 * <p>
 * 本地登记表：一个资产最多一行，folder_id = 0 表示"未分类"；
 * 拖拽换目录 = UPDATE folder_id（单归属由唯一键 uk_space_asset 兜底）
 *
 * @author LIANGXUANWEI
 */
@TableName(value = "portal_asset_folder_rel")
@Data
public class PortalAssetFolderRel implements Serializable {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 本地目录ID，0=未分类
     */
    private Long folderId;

    /**
     * 外部资产ID
     */
    private String resourceId;

    /**
     * 资产类型：MODEL-模型, TABLE-物理表, METRIC-指标
     */
    private String resourceType;

    /**
     * 资产名称（冗余存储方便展示）
     */
    private String resourceName;

    /**
     * 空间编码
     */
    private String spaceCode;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private Date createTime;

    private static final long serialVersionUID = 1L;
}
