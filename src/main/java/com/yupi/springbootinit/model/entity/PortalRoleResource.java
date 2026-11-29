package com.yupi.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 角色与资源关联授权实体
 *
 * @author Gemini CLI
 */
@TableName(value = "portal_role_resource")
@Data
public class PortalRoleResource implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 本地角色ID
     */
    private Long roleId;

    /**
     * 空间编码
     */
    private String spaceCode;

    /**
     * 资源类型：MODEL/TABLE/METRIC/FOLDER
     */
    private String resourceType;

    /**
     * 资源ID
     */
    private String resourceId;

    /**
     * 资源名称
     */
    private String resourceName;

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
