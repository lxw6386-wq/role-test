package com.yupi.springbootinit.controller;

import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.model.dto.asset.FolderAssetMountRequest;
import com.yupi.springbootinit.model.dto.asset.FolderAssetUnmountRequest;
import com.yupi.springbootinit.model.entity.PortalAssetFolderRel;
import com.yupi.springbootinit.service.PortalAssetFolderRelService;
import java.util.List;
import java.util.Map;
import javax.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 资产-目录挂载接口（资产管理页面：资产拖拽入目录 / 移出 / 目录内资产列表 / 目录资产计数）
 * <p>
 * 数据约定：
 * 1. "全部分类"不落表，直接返回外部资产接口的全量数据；
 * 2. "未分类" = 没有挂载记录的资产（前端用全量数据与挂载记录做差集）；
 * 3. 本模块只维护"已挂载到自定义目录"的资产（portal_asset_folder_rel，单归属）。
 *
 * @author LIANGXUANWEI
 */
@RestController
@RequestMapping("/asset-folder")
public class PortalAssetFolderRelController {

    @Resource
    private PortalAssetFolderRelService portalAssetFolderRelService;

    /**
     * 拖拽资产入目录（支持批量；资产已在其他目录时为移动到本目录）
     *
     * @param mountRequest
     * @return 成功挂载的资产数量
     */
    @PostMapping("/mount")
    public BaseResponse<Long> mountAssets(@RequestBody FolderAssetMountRequest mountRequest) {
        long count = portalAssetFolderRelService.mountAssets(mountRequest);
        return ResultUtils.success(count);
    }

    /**
     * 移出资产（回到"未分类"，删除挂载记录；支持批量）
     *
     * @param unmountRequest
     * @return 成功移出的资产数量
     */
    @PostMapping("/unmount")
    public BaseResponse<Long> unmountAssets(@RequestBody FolderAssetUnmountRequest unmountRequest) {
        long count = portalAssetFolderRelService.unmountAssets(unmountRequest);
        return ResultUtils.success(count);
    }

    /**
     * 查询目录下已挂载的资产（仅标识三元组，详情由前端与外部资产接口数据关联渲染）
     *
     * @param spaceCode
     * @param folderId
     * @return
     */
    @GetMapping("/list")
    public BaseResponse<List<PortalAssetFolderRel>> listByFolder(
            @RequestParam("spaceCode") String spaceCode,
            @RequestParam("folderId") Long folderId) {
        List<PortalAssetFolderRel> list = portalAssetFolderRelService.listByFolder(spaceCode, folderId);
        return ResultUtils.success(list);
    }

    /**
     * 查询空间下所有挂载记录（前端渲染"未分类"差集、目录资产归属展示用）
     *
     * @param spaceCode
     * @return
     */
    @GetMapping("/all")
    public BaseResponse<List<PortalAssetFolderRel>> listAll(@RequestParam("spaceCode") String spaceCode) {
        List<PortalAssetFolderRel> list = portalAssetFolderRelService.listAll(spaceCode);
        return ResultUtils.success(list);
    }

    /**
     * 统计各目录资产数量（目录树节点角标）
     *
     * @param spaceCode
     * @return folderId -> 资产数量
     */
    @GetMapping("/count")
    public BaseResponse<Map<Long, Long>> countByFolder(@RequestParam("spaceCode") String spaceCode) {
        Map<Long, Long> countMap = portalAssetFolderRelService.countByFolder(spaceCode);
        return ResultUtils.success(countMap);
    }
}
