package com.yupi.springbootinit.model.dto.asset;

import java.io.Serializable;
import lombok.Data;

/**
 * 资产标识项（外部接口资产的三元组）
 *
 * @author LIANGXUANWEI
 */
@Data
public class FolderAssetItem implements Serializable {

    /**
     * 资产类型：MODEL-模型, TABLE-物理表, METRIC-指标
     */
    private String resourceType;

    /**
     * 外部资产ID
     */
    private String resourceId;

    /**
     * 资产名称（冗余，用于本地展示）
     */
    private String resourceName;

    private static final long serialVersionUID = 1L;
}
