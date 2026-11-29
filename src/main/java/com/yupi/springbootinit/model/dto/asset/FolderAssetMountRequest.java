package com.yupi.springbootinit.model.dto.asset;

import java.io.Serializable;
import java.util.List;
import lombok.Data;

/**
 * 资产挂载请求（把资产拖入目录；资产已在其他目录时等同于移动到本目录）
 * <p>约定："全部分类"与"未分类"不落表，本接口仅登记挂入自定义目录的资产
 *
 * @author LIANGXUANWEI
 */
@Data
public class FolderAssetMountRequest implements Serializable {

    /**
     * 所属空间编码
     */
    private String spaceCode;

    /**
     * 目标目录ID（必须为真实目录，不能为 0）
     */
    private Long folderId;

    /**
     * 被拖拽的资产列表（支持单个或多个）
     */
    private List<FolderAssetItem> assets;

    private static final long serialVersionUID = 1L;
}
