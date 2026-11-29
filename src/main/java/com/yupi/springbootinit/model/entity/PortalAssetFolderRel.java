package com.yupi.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 资产-目录关联映射实体
 *
 * @author Gemini CLI
 */
@TableName(value = "portal_asset_folder_rel")
@Data
public class PortalAssetFolderRel implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 本地目录ID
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
     * 资产名称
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
    private Date createdTime;

    private static final long serialVersionUID = 1L;
}
