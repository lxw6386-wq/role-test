package com.yupi.springbootinit.model.dto.folder;

import java.io.Serializable;
import lombok.Data;

/**
 * 新建目录请求（需求：弹出框仅展示目录名称 + 创建路径）
 * <p>参数校验在 Service 层完成（模板未引入 validation 依赖）
 *
 * @author LIANGXUANWEI
 */
@Data
public class FolderAddRequest implements Serializable {

    /**
     * 所属空间编码
     */
    private String spaceCode;

    /**
     * 目录名称
     */
    private String name;

    /**
     * 父目录ID，不传或传 0 表示创建顶级目录（创建路径）
     */
    private Long parentId;

    private static final long serialVersionUID = 1L;
}
