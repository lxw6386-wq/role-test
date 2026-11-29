package com.yupi.springbootinit.model.dto.asset;

import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * 资产移出请求（把资产从目录移出，回到"未分类"）
 * <p>约定：移出 = 删除挂载记录；"未分类" = 没有挂载记录的资产
 *
 * @author LIANGXUANWEI
 */
@Data
public class FolderAssetUnmountRequest implements Serializable {

    /**
     * 所属空间编码
     */
    private String spaceCode;

    /**
     * 被移出的资产列表（支持单个或多个）
     */
    private List<FolderAssetItem> resources;

    private static final long serialVersionUID = 1L;
}
