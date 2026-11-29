package com.yupi.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 资产目录树实体（对应表 portal_asset_folder，最多三级）
 *
 * @author LIANGXUANWEI
 */
@TableName(value = "portal_asset_folder")
@Data
public class PortalAssetFolder implements Serializable {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 目录名称
     */
    private String name;

    /**
     * 父目录ID，0为根目录
     */
    private Long parentId;

    /**
     * 层级：1-3级
     */
    private Integer level;

    /**
     * 所属空间编码
     */
    private String spaceCode;

    /**
     * 排序字段
     */
    private Integer sort;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 修改人
     */
    private String updatedBy;

    /**
     * 修改时间
     */
    private Date updatedTime;

    private static final long serialVersionUID = 1L;
}
