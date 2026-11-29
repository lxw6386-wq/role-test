package com.yupi.springbootinit.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.constant.FolderConstant;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.mapper.PortalAssetFolderMapper;
import com.yupi.springbootinit.mapper.PortalAssetFolderRelMapper;
import com.yupi.springbootinit.model.dto.folder.FolderAddRequest;
import com.yupi.springbootinit.model.dto.folder.FolderMoveRequest;
import com.yupi.springbootinit.model.dto.folder.FolderQueryRequest;
import com.yupi.springbootinit.model.dto.folder.FolderUpdateRequest;
import com.yupi.springbootinit.model.entity.PortalAssetFolder;
import com.yupi.springbootinit.model.entity.PortalAssetFolderRel;
import com.yupi.springbootinit.model.vo.FolderVO;
import com.yupi.springbootinit.service.PortalAssetFolderService;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 资产目录树服务实现
 *
 * @author LIANGXUANWEI
 */
@Service
public class PortalAssetFolderServiceImpl extends ServiceImpl<PortalAssetFolderMapper, PortalAssetFolder>
        implements PortalAssetFolderService {

    @Resource
    private PortalAssetFolderRelMapper portalAssetFolderRelMapper;

    @Override
    public Long addFolder(FolderAddRequest addRequest) {
        if (addRequest == null || StringUtils.isBlank(addRequest.getSpaceCode())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "空间编码不能为空");
        }
        String name = StringUtils.trimToEmpty(addRequest.getName());
        if (StringUtils.isBlank(name)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "目录名称不能为空");
        }
        if (name.length() > 128) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "目录名称过长");
        }
        long parentId = addRequest.getParentId() == null ? FolderConstant.ROOT_PARENT_ID : addRequest.getParentId();

        // 计算层级：顶级为 1 级，其余为父级 + 1，最多 3 级
        int level = 1;
        if (parentId != FolderConstant.ROOT_PARENT_ID) {
            PortalAssetFolder parent = this.getById(parentId);
            if (parent == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "父目录不存在");
            }
            level = parent.getLevel() + 1;
            if (level > FolderConstant.MAX_LEVEL) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "目录最多支持三级");
            }
        }

        // 同一空间、同一父目录下名称唯一
        this.checkNameUnique(addRequest.getSpaceCode(), parentId, name, null);

        PortalAssetFolder folder = new PortalAssetFolder();
        folder.setName(name);
        folder.setParentId(parentId);
        folder.setLevel(level);
        folder.setSpaceCode(addRequest.getSpaceCode());
        folder.setSort(0);
        // TODO 接入登录态后从当前会话取创建人
        folder.setCreatedBy(null);
        this.save(folder);
        return folder.getId();
    }

    @Override
    public boolean updateFolder(FolderUpdateRequest updateRequest) {
        if (updateRequest == null || updateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "目录ID不能为空");
        }
        PortalAssetFolder oldFolder = this.getById(updateRequest.getId());
        if (oldFolder == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "目录不存在");
        }
        PortalAssetFolder update = new PortalAssetFolder();
        update.setId(oldFolder.getId());

        String name = StringUtils.trimToNull(updateRequest.getName());
        if (name != null) {
            if (name.length() > 128) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "目录名称过长");
            }
            // 改名时校验同级重名（排除自身）
            this.checkNameUnique(oldFolder.getSpaceCode(), oldFolder.getParentId(), name, oldFolder.getId());
            update.setName(name);
        }
        if (updateRequest.getSort() != null) {
            update.setSort(updateRequest.getSort());
        }
        // TODO 接入登录态后从当前会话取修改人
        update.setUpdatedBy(null);
        return this.updateById(update);
    }

    @Override
    public boolean moveFolder(FolderMoveRequest moveRequest) {
        if (moveRequest == null || moveRequest.getId() == null || moveRequest.getTargetParentId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数不能为空");
        }
        Long id = moveRequest.getId();
        long targetParentId = moveRequest.getTargetParentId();
        if (Objects.equals(id, targetParentId)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "不能移动到自身");
        }
        PortalAssetFolder folder = this.getById(id);
        if (folder == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "目录不存在");
        }
        if (Objects.equals(folder.getParentId(), targetParentId)) {
            // 位置未变化，直接返回成功
            return true;
        }

        int newLevel;
        if (targetParentId == FolderConstant.ROOT_PARENT_ID) {
            newLevel = 1;
        } else {
            PortalAssetFolder targetParent = this.getById(targetParentId);
            if (targetParent == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "目标父目录不存在");
            }
            // 防环：目标父目录不能是被移动目录自身或其子孙节点
            long cursor = targetParent.getId();
            while (cursor != FolderConstant.ROOT_PARENT_ID) {
                if (Objects.equals(cursor, id)) {
                    throw new BusinessException(ErrorCode.PARAMS_ERROR, "不能移动到自己的子目录下");
                }
                PortalAssetFolder current = this.getById(cursor);
                if (current == null) {
                    break;
                }
                cursor = current.getParentId();
            }
            newLevel = targetParent.getLevel() + 1;
        }

        // 三级深度限制：移动后子树整体深度不能超过 3 级
        int subTreeDepth = this.getSubTreeMaxDepth(id);
        if (newLevel + subTreeDepth - 1 > FolderConstant.MAX_LEVEL) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "移动后目录层级超过三级限制");
        }

        // 目标父目录下名称唯一
        this.checkNameUnique(folder.getSpaceCode(), targetParentId, folder.getName(), id);

        PortalAssetFolder update = new PortalAssetFolder();
        update.setId(id);
        update.setParentId(targetParentId);
        update.setLevel(newLevel);
        // TODO 接入登录态后从当前会话取修改人
        update.setUpdatedBy(null);
        boolean result = this.updateById(update);
        if (result && newLevel != folder.getLevel()) {
            // 层级变化时级联更新所有子孙节点的 level
            this.updateChildrenLevel(id, newLevel);
        }
        return result;
    }

    @Override
    public boolean deleteFolder(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "目录ID不能为空");
        }
        PortalAssetFolder folder = this.getById(id);
        if (folder == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "目录不存在");
        }
        // 需求：仅空目录支持删除
        long childCount = this.count(new QueryWrapper<PortalAssetFolder>().eq("parent_id", id));
        if (childCount > 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "目录下存在子目录，无法删除");
        }
        long assetCount = portalAssetFolderRelMapper.selectCount(
                new QueryWrapper<PortalAssetFolderRel>().eq("folder_id", id));
        if (assetCount > 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "目录下存在资产，无法删除");
        }
        return this.removeById(id);
    }

    @Override
    public List<FolderVO> getFolderTree(String spaceCode) {
        if (StringUtils.isBlank(spaceCode)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "空间编码不能为空");
        }
        List<PortalAssetFolder> folderList = this.list(new QueryWrapper<PortalAssetFolder>()
                .eq("space_code", spaceCode)
                .orderByAsc("sort")
                .orderByAsc("create_time"));
        if (CollUtil.isEmpty(folderList)) {
            return new ArrayList<>();
        }
        Map<Long, List<PortalAssetFolder>> parentIdMap = folderList.stream()
                .collect(Collectors.groupingBy(PortalAssetFolder::getParentId));
        return this.buildTree(FolderConstant.ROOT_PARENT_ID, parentIdMap);
    }

    @Override
    public List<PortalAssetFolder> listFolders(FolderQueryRequest queryRequest) {
        if (queryRequest == null || StringUtils.isBlank(queryRequest.getSpaceCode())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "空间编码不能为空");
        }
        QueryWrapper<PortalAssetFolder> queryWrapper = new QueryWrapper<PortalAssetFolder>()
                .eq("space_code", queryRequest.getSpaceCode())
                .like(StringUtils.isNotBlank(queryRequest.getName()), "name", queryRequest.getName())
                .orderByAsc("level")
                .orderByAsc("sort")
                .orderByAsc("create_time");
        return this.list(queryWrapper);
    }

    /**
     * 校验同一空间、同一父目录下目录名称唯一
     *
     * @param spaceCode
     * @param parentId
     * @param name
     * @param excludeId 需要排除的目录ID（改名场景传自身ID，新建传 null）
     */
    private void checkNameUnique(String spaceCode, long parentId, String name, Long excludeId) {
        QueryWrapper<PortalAssetFolder> queryWrapper = new QueryWrapper<PortalAssetFolder>()
                .eq("space_code", spaceCode)
                .eq("parent_id", parentId)
                .eq("name", name);
        if (excludeId != null) {
            queryWrapper.ne("id", excludeId);
        }
        long count = this.count(queryWrapper);
        if (count > 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "同级目录下已存在同名目录");
        }
    }

    /**
     * 获取目录子树的最大深度（以该目录为 1 层）
     *
     * @param folderId
     * @return
     */
    private int getSubTreeMaxDepth(long folderId) {
        List<PortalAssetFolder> children = this.list(
                new QueryWrapper<PortalAssetFolder>().eq("parent_id", folderId));
        if (CollUtil.isEmpty(children)) {
            return 1;
        }
        int maxChildDepth = 0;
        for (PortalAssetFolder child : children) {
            maxChildDepth = Math.max(maxChildDepth, this.getSubTreeMaxDepth(child.getId()));
        }
        return maxChildDepth + 1;
    }

    /**
     * 级联更新子孙节点的层级（移动跨级后调用）
     *
     * @param folderId
     * @param rootLevel 该子树根节点的新层级
     */
    private void updateChildrenLevel(long folderId, int rootLevel) {
        List<PortalAssetFolder> children = this.list(
                new QueryWrapper<PortalAssetFolder>().eq("parent_id", folderId));
        if (CollUtil.isEmpty(children)) {
            return;
        }
        for (PortalAssetFolder child : children) {
            PortalAssetFolder update = new PortalAssetFolder();
            update.setId(child.getId());
            update.setLevel(rootLevel + 1);
            this.updateById(update);
            this.updateChildrenLevel(child.getId(), rootLevel + 1);
        }
    }

    /**
     * 递归构建目录树
     *
     * @param parentId
     * @param parentIdMap
     * @return
     */
    private List<FolderVO> buildTree(long parentId, Map<Long, List<PortalAssetFolder>> parentIdMap) {
        List<PortalAssetFolder> children = parentIdMap.get(parentId);
        if (CollUtil.isEmpty(children)) {
            return new ArrayList<>();
        }
        return children.stream()
                .sorted(Comparator.comparing(PortalAssetFolder::getSort)
                        .thenComparing(PortalAssetFolder::getCreateTime))
                .map(folder -> {
                    FolderVO vo = new FolderVO();
                    vo.setId(folder.getId());
                    vo.setName(folder.getName());
                    vo.setParentId(folder.getParentId());
                    vo.setLevel(folder.getLevel());
                    vo.setSort(folder.getSort());
                    vo.setCreateTime(folder.getCreateTime());
                    vo.setChildren(this.buildTree(folder.getId(), parentIdMap));
                    return vo;
                })
                .collect(Collectors.toList());
    }
}
