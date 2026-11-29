package com.yupi.springbootinit.model.vo;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;

/**
 * 目录树节点视图
 *
 * @author LIANGXUANWEI
 */
@Data
public class FolderVO implements Serializable {

    /**
     * 目录ID
     */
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
     * 排序值
     */
    private Integer sort;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 子目录
     */
    private List<FolderVO> children;

    private static final long serialVersionUID = 1L;
}
