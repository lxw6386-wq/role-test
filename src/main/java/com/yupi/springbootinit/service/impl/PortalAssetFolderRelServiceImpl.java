package com.yupi.springbootinit.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.constant.FolderConstant;
import com.yupi.springbootinit.exception.BusinessException;
import com.yupi.springbootinit.mapper.PortalAssetFolderRelMapper;
import com.yupi.springbootinit.model.dto.asset.FolderAssetItem;
import com.yupi.springbootinit.model.dto.asset.FolderAssetMountRequest;
import com.yupi.springbootinit.model.dto.asset.FolderAssetUnmountRequest;
import com.yupi.springbootinit.model.entity.PortalAssetFolder;
import com.yupi.springbootinit.model.entity.PortalAssetFolderRel;
import com.yupi.springbootinit.service.PortalAssetFolderRelService;
import com.yupi.springbootinit.service.PortalAssetFolderService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 资产-目录归属服务实现
 *
 * @author LIANGXUANWEI
 */
@Service
public class PortalAssetFolderRelServiceImpl extends ServiceImpl<PortalAssetFolderRelMapper, PortalAssetFolderRel>
        implements PortalAssetFolderRelService {

    @Resource
    private PortalAssetFolderService portalAssetFolderService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public long mountAssets(FolderAssetMountRequest mountRequest) {
        if (mountRequest == null || StringUtils.isBlank(mountRequest.getSpaceCode())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "空间编码不能为空");
        }
        if (CollUtil.isEmpty(mountRequest.getAssets())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "资产列表不能为空");
        }
        Long folderId = mountRequest.getFolderId();
        if (folderId == null || folderId <= FolderConstant.UNCLASSIFIED_FOLDER_ID) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "目标目录ID不能为空");
        }
        // 目标目录必须存在且属于同一空间
        PortalAssetFolder folder = portalAssetFolderService.getById(folderId);
        if (folder == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "目标目录不存在");
        }
        if (!StringUtils.equals(folder.getSpaceCode(), mountRequest.getSpaceCode())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "目标目录不属于当前空间");
        }

        long successCount = 0L;
        for (FolderAssetItem asset : mountRequest.getAssets()) {
            this.checkAssetItem(asset);
            // 单归属：按唯一键查询已有记录，有则移动（UPDATE folder_id），无则挂载（INSERT）
            PortalAssetFolderRel exist = this.getOne(new QueryWrapper<PortalAssetFolderRel>()
                    .eq("space_code", mountRequest.getSpaceCode())
                    .eq("resource_type", asset.getResourceType())
                    .eq("resource_id", asset.getResourceId()));
            if (exist != null) {
                if (Objects.equals(exist.getFolderId(), folderId)) {
                    continue;
                }
                PortalAssetFolderRel update = new PortalAssetFolderRel();
                update.setId(exist.getId());
                update.setFolderId(folderId);
                this.updateById(update);
            } else {
                PortalAssetFolderRel rel = new PortalAssetFolderRel();
                rel.setFolderId(folderId);
                rel.setSpaceCode(mountRequest.getSpaceCode());
                rel.setResourceType(asset.getResourceType());
                rel.setResourceId(asset.getResourceId());
                rel.setResourceName(asset.getResourceName());
                // TODO 接入登录态后从当前会话取创建人
                rel.setCreatedBy(null);
                this.save(rel);
            }
            successCount++;
        }
        return successCount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public long unmountAssets(FolderAssetUnmountRequest unmountRequest) {
        if (unmountRequest == null || StringUtils.isBlank(unmountRequest.getSpaceCode())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "空间编码不能为空");
        }
        if (CollUtil.isEmpty(unmountRequest.getResources())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "资产列表不能为空");
        }
        long successCount = 0L;
        for (FolderAssetItem asset : unmountRequest.getResources()) {
            this.checkAssetItem(asset);
            // 移出 = 删除挂载记录；"未分类" = 无挂载记录的资产
            boolean removed = this.remove(new QueryWrapper<PortalAssetFolderRel>()
                    .eq("space_code", unmountRequest.getSpaceCode())
                    .eq("resource_type", asset.getResourceType())
                    .eq("resource_id", asset.getResourceId()));
            if (removed) {
                successCount++;
            }
        }
        return successCount;
    }

    @Override
    public List<PortalAssetFolderRel> listByFolder(String spaceCode, Long folderId) {
        if (StringUtils.isBlank(spaceCode)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "空间编码不能为空");
        }
        if (folderId == null || folderId <= FolderConstant.UNCLASSIFIED_FOLDER_ID) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "目录ID不能为空");
        }
        return this.list(new QueryWrapper<PortalAssetFolderRel>()
                .eq("space_code", spaceCode)
                .eq("folder_id", folderId)
                .orderByAsc("create_time"));
    }

    @Override
    public List<PortalAssetFolderRel> listAll(String spaceCode) {
        if (StringUtils.isBlank(spaceCode)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "空间编码不能为空");
        }
        return this.list(new QueryWrapper<PortalAssetFolderRel>()
                .eq("space_code", spaceCode)
                .orderByAsc("create_time"));
    }

    @Override
    public Map<Long, Long> countByFolder(String spaceCode) {
        if (StringUtils.isBlank(spaceCode)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "空间编码不能为空");
        }
        List<Map<String, Object>> rows = this.listMaps(new QueryWrapper<PortalAssetFolderRel>()
                .select("folder_id", "count(*) as cnt")
                .eq("space_code", spaceCode)
                .groupBy("folder_id"));
        Map<Long, Long> result = new HashMap<>();
        for (Map<String, Object> row : rows) {
            Object folderId = row.get("folder_id");
            Object cnt = row.get("cnt");
            if (folderId != null && cnt != null) {
                result.put(Long.valueOf(folderId.toString()), Long.valueOf(cnt.toString()));
            }
        }
        return result;
    }

    /**
     * 校验资产三元组参数
     *
     * @param asset
     */
    private void checkAssetItem(FolderAssetItem asset) {
        if (asset == null || StringUtils.isBlank(asset.getResourceId())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "资产ID不能为空");
        }
        String type = StringUtils.upperCase(StringUtils.trimToEmpty(asset.getResourceType()));
        if (!FolderConstant.RESOURCE_TYPES.contains(type)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "资产类型不合法：" + asset.getResourceType());
        }
        // 归一化写回，保证入库统一大写
        asset.setResourceType(type);
    }
}
