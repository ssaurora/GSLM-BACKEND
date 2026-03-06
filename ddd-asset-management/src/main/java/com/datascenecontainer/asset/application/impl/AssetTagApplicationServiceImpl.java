package com.datascenecontainer.asset.application.impl;

import com.datascenecontainer.asset.application.AssetTagService;
import com.datascenecontainer.asset.domain.common.NotFoundException;
import com.datascenecontainer.asset.domain.common.ValidationException;
import com.datascenecontainer.asset.domain.model.Asset;
import com.datascenecontainer.asset.domain.port.AssetRepository;
import com.datascenecontainer.asset.domain.vo.AssetId;
import com.datascenecontainer.asset.domain.vo.Tag;
import com.datascenecontainer.asset.domain.vo.TagType;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class AssetTagApplicationServiceImpl implements AssetTagService {
    private final AssetRepository assetRepository;

    public AssetTagApplicationServiceImpl(AssetRepository assetRepository) {
        this.assetRepository = assetRepository;
    }

    @Override
    public Asset getFileTag(String fileId) {
        Asset asset = assetRepository.find(new AssetId(fileId));
        if (asset == null) {
            throw new NotFoundException("未找到该文件！");
        }
        return asset;
    }

    @Override
    public void updateFileTag(String userId, String fileId, String type, List<String> location, List<String> attr, List<String> other) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("用户ID不能为空");
        }
        Asset asset = assetRepository.find(new AssetId(fileId));
        if (asset == null) {
            throw new NotFoundException("未找到该文件！");
        }
        Set<Tag> tags = toTags(type, location, attr, other);
        asset.replaceTags(tags);
        if (asset.getCreatedUser() == null || asset.getCreatedUser().trim().isEmpty()) {
            asset.setCreated(userId, asset.getCreatedTime());
        }
        assetRepository.save(asset);
    }

    @Override
    public void deleteFileTag(String fileId) {
        Asset asset = assetRepository.find(new AssetId(fileId));
        if (asset == null) {
            throw new NotFoundException("未找到该文件！");
        }
        asset.clearTags();
        assetRepository.save(asset);
    }

    @Override
    public List<Asset> getAllFileTag(String userId) {
        List<Asset> assets = assetRepository.findByCreatedUser(userId);
        return assets == null ? java.util.Collections.emptyList() : assets;
    }

    private Set<Tag> toTags(String type, List<String> location, List<String> attr, List<String> other) {
        Set<Tag> tags = new HashSet<>();
        if (type != null && !type.trim().isEmpty()) {
            tags.add(new Tag(TagType.TYPE, type));
        }
        if (location != null) {
            location.stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .forEach(v -> tags.add(new Tag(TagType.LOCATION, v)));
        }
        if (attr != null) {
            attr.stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .forEach(v -> tags.add(new Tag(TagType.ATTR, v)));
        }
        if (other != null) {
            other.stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .forEach(v -> tags.add(new Tag(TagType.OTHER, v)));
        }
        return tags;
    }
}
