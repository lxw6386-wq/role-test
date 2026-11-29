package com.yupi.springbootinit.controller;

import com.yupi.springbootinit.common.BaseResponse;
import com.yupi.springbootinit.common.DeleteRequest;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.common.ResultUtils;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.model.dto.folder.FolderAddRequest;
import com.yupi.springbootinit.model.dto.folder.FolderMoveRequest;
import com.yupi.springbootinit.model.dto.folder.FolderQueryRequest;
import com.yupi.springbootinit.model.dto.folder.FolderUpdateRequest;
import com.yupi.springbootinit.model.entity.PortalAssetFolder;
import com.yupi.springbootinit.model.vo.FolderVO;
import com.yupi.springbootinit.service.PortalAssetFolderService;
import java.util.List;
import javax.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 资产目录接口（资产管理页面左侧目录树）
 *
 * @author LIANGXUANWEI
 */
@RestController
@RequestMapping("/folder")
public class PortalAssetFolderController {

    @Resource
    private PortalAssetFolderService portalAssetFolderService;

    /**
     * 新建目录（弹出框：目录名称 + 创建路径）
     *
     * @param addRequest
     * @return 新目录ID
     */
    @PostMapping("/add")
    public BaseResponse<Long> addFolder(@RequestBody FolderAddRequest addRequest) {
        Long folderId = portalAssetFolderService.addFolder(addRequest);
        return ResultUtils.success(folderId);
    }

    /**
     * 更新目录（改名 / 调整排序）
     *
     * @param updateRequest
     * @return
     */
    @PostMapping("/update")
    public BaseResponse<Boolean> updateFolder(@RequestBody FolderUpdateRequest updateRequest) {
        boolean result = portalAssetFolderService.updateFolder(updateRequest);
        return ResultUtils.success(result);
    }

    /**
     * 拖拽移动目录（支持跨级）
     *
     * @param moveRequest
     * @return
     */
    @PostMapping("/move")
    public BaseResponse<Boolean> moveFolder(@RequestBody FolderMoveRequest moveRequest) {
        boolean result = portalAssetFolderService.moveFolder(moveRequest);
        return ResultUtils.success(result);
    }

    /**
     * 删除目录（仅空目录可删除）
     *
     * @param deleteRequest
     * @return
     */
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteFolder(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "目录ID不能为空");
        }
        boolean result = portalAssetFolderService.deleteFolder(deleteRequest.getId());
        return ResultUtils.success(result);
    }

    /**
     * 获取空间下的完整目录树
     *
     * @param spaceCode
     * @return
     */
    @GetMapping("/tree")
    public BaseResponse<List<FolderVO>> getFolderTree(@RequestParam("spaceCode") String spaceCode) {
        List<FolderVO> tree = portalAssetFolderService.getFolderTree(spaceCode);
        return ResultUtils.success(tree);
    }

    /**
     * 平铺查询目录列表（支持名称模糊检索）
     *
     * @param spaceCode
     * @param name
     * @return
     */
    @GetMapping("/list")
    public BaseResponse<List<PortalAssetFolder>> listFolders(@RequestParam("spaceCode") String spaceCode,
            @RequestParam(value = "name", required = false) String name) {
        FolderQueryRequest queryRequest = new FolderQueryRequest();
        queryRequest.setSpaceCode(spaceCode);
        queryRequest.setName(name);
        List<PortalAssetFolder> list = portalAssetFolderService.listFolders(queryRequest);
        return ResultUtils.success(list);
    }
}
