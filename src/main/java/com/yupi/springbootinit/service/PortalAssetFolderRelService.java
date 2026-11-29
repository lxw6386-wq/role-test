package com.yupi.springbootinit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yupi.springbootinit.model.dto.asset.FolderAssetMountRequest;
import com.yupi.springbootinit.model.dto.asset.FolderAssetUnmountRequest;
import com.yupi.springbootinit.model.entity.PortalAssetFolderRel;
import java.util.List;
import java.util.Map;

/**
 * 资产-目录归属服务
 *
 * @author LIANGXUANWEI
 */
public interface PortalAssetFolderRelService extends IService<PortalAssetFolderRel> {

    /**
     * 挂载资产到目录（支持批量；资产已在其他目录时为移动，单归属由唯一键兜底）
     *
     * @param mountRequest
     * @return 成功挂载的资产数量
     */
    long mountAssets(FolderAssetMountRequest mountRequest);

    /**
     * 移出资产（删除挂载记录，回到"未分类"；支持批量）
     *
     * @param unmountRequest
     * @return 成功移出的资产数量
     */
    long unmountAssets(FolderAssetUnmountRequest unmountRequest);

    /**
     * 查询目录下已挂载的资产（仅三元组标识，资产详情由前端与外部接口数据关联）
     *
     * @param spaceCode
     * @param folderId  真实目录ID（不含"未分类"）
     * @return
     */
    List<PortalAssetFolderRel> listByFolder(String spaceCode, Long folderId);

    /**
     * 查询空间下所有挂载记录（前端渲染树计数、未分类差集用）
     *
     * @param spaceCode
     * @return
     */
    List<PortalAssetFolderRel> listAll(String spaceCode);

    /**
     * 统计各目录下的资产数量
     *
     * @param spaceCode
     * @return folderId -> 资产数量
     */
    Map<Long, Long> countByFolder(String spaceCode);
}
