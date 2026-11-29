package com.yupi.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 空间角色实体
 *
 * @author Gemini CLI
 */
@TableName(value = "portal_role")
@Data
public class PortalRole implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 角色名称
     */
    private String name;

    /**
     * 角色编码
     */
    private String roleCode;

    /**
     * 角色类型：1-管理角色, 2-查看角色
     */
    private Integer type;

    /**
     * 父角色ID
     */
    private Long parentRoleId;

    /**
     * 所属空间编码
     */
    private String spaceCode;

    /**
     * 所属目录ID
     */
    private Long folderId;

    /**
     * 角色描述
     */
    private String description;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private Date createdTime;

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
