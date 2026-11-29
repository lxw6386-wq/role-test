package com.yupi.springbootinit.model.dto.folder;

import java.io.Serializable;
import lombok.Data;

/**
 * 目录查询请求（平铺列表 / 检索）
 * <p>参数校验在 Service 层完成（模板未引入 validation 依赖）
 *
 * @author LIANGXUANWEI
 */
@Data
public class FolderQueryRequest implements Serializable {

    /**
     * 所属空间编码
     */
    private String spaceCode;

    /**
     * 目录名称关键字（模糊检索）
     */
    private String name;

    private static final long serialVersionUID = 1L;
}
