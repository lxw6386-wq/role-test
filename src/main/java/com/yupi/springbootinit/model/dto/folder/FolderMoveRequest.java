package com.yupi.springbootinit.model.dto.folder;

import java.io.Serializable;
import lombok.Data;

/**
 * 目录拖拽移动请求（需求：目录支持跨级拖拽位置）
 * <p>参数校验在 Service 层完成（模板未引入 validation 依赖）
 *
 * @author LIANGXUANWEI
 */
@Data
public class FolderMoveRequest implements Serializable {

    /**
     * 被移动的目录ID
     */
    private Long id;

    /**
     * 目标父目录ID，0 表示移动为顶级目录
     */
    private Long targetParentId;

    private static final long serialVersionUID = 1L;
}
