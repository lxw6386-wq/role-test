package com.yupi.springbootinit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yupi.springbootinit.model.dto.folder.FolderAddRequest;
import com.yupi.springbootinit.model.dto.folder.FolderMoveRequest;
import com.yupi.springbootinit.model.dto.folder.FolderQueryRequest;
import com.yupi.springbootinit.model.dto.folder.FolderUpdateRequest;
import com.yupi.springbootinit.model.entity.PortalAssetFolder;
import com.yupi.springbootinit.model.vo.FolderVO;
import java.util.List;

/**
 * 资产目录树服务
 *
 * @author LIANGXUANWEI
 */
public interface PortalAssetFolderService extends IService<PortalAssetFolder> {

    /**
     * 新建目录（校验三级限制、同级重名）
     *
     * @param addRequest
     * @return 新目录ID
     */
    Long addFolder(FolderAddRequest addRequest);

    /**
     * 更新目录（改名 / 调整排序）
     *
     * @param updateRequest
     * @return
     */
    boolean updateFolder(FolderUpdateRequest updateRequest);

    /**
     * 拖拽移动目录（支持跨级，校验防环与三级深度限制）
     *
     * @param moveRequest
     * @return
     */
    boolean moveFolder(FolderMoveRequest moveRequest);

    /**
     * 删除目录（仅空目录可删除：无子目录且无挂载资产）
     *
     * @param id
     * @return
     */
    boolean deleteFolder(Long id);

    /**
     * 获取空间下的完整目录树
     *
     * @param spaceCode
     * @return
     */
    List<FolderVO> getFolderTree(String spaceCode);

    /**
     * 平铺查询目录列表（支持名称模糊检索）
     *
     * @param queryRequest
     * @return
     */
    List<PortalAssetFolder> listFolders(FolderQueryRequest queryRequest);
}
