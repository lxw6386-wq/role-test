package com.yupi.springbootinit.model.dto.folder;

import java.io.Serializable;
import lombok.Data;

/**
 * 更新目录请求（改名 / 调整排序）
 * <p>参数校验在 Service 层完成（模板未引入 validation 依赖）
 *
 * @author LIANGXUANWEI
 */
@Data
public class FolderUpdateRequest implements Serializable {

    /**
     * 目录ID
     */
    private Long id;

    /**
     * 目录名称
     */
    private String name;

    /**
     * 排序值
     */
    private Integer sort;

    private static final long serialVersionUID = 1L;
}
