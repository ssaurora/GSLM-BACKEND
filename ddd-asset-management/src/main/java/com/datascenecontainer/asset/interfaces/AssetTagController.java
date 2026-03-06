package com.datascenecontainer.asset.interfaces;

import com.datascenecontainer.asset.application.AssetTagService;
import com.datascenecontainer.asset.domain.common.ForbiddenException;
import com.datascenecontainer.asset.domain.common.NotFoundException;
import com.datascenecontainer.asset.domain.common.ValidationException;
import com.datascenecontainer.asset.domain.model.Asset;
import com.datascenecontainer.asset.domain.vo.Tag;
import com.datascenecontainer.asset.domain.vo.TagType;
import com.datascenecontainer.asset.interfaces.dto.FileTagDTO;
import com.datascenecontainer.asset.interfaces.dto.UpdateFileTagDTO;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/file-tag")
public class AssetTagController implements AssetTagApi {

    private final AssetTagService assetTagService;

    public AssetTagController(AssetTagService assetTagService) {
        this.assetTagService = assetTagService;
    }

    @Override
    @GetMapping("/{fileId}")
    public ApiResponse<FileTagDTO> getFileTag(@PathVariable("fileId") String fileId) {
        try {
            Asset asset = assetTagService.getFileTag(fileId);
            return ApiResponse.ok(toDto(asset));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    @PostMapping("/{userId}/{fileId}")
    public ApiResponse<String> updateFileTag(@PathVariable("userId") String userId, @PathVariable("fileId") String fileId, @RequestBody UpdateFileTagDTO updateFileTagDTO) {
        try {
            assetTagService.updateFileTag(
                    userId,
                    fileId,
                    updateFileTagDTO == null ? null : updateFileTagDTO.getType(),
                    updateFileTagDTO == null ? null : updateFileTagDTO.getLocation(),
                    updateFileTagDTO == null ? null : updateFileTagDTO.getAttr(),
                    updateFileTagDTO == null ? null : updateFileTagDTO.getOther()
            );
            return ApiResponse.ok("更新成功！");
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    @DeleteMapping("/{fileId}")
    public ApiResponse<String> deleteFileTag(@PathVariable("fileId") String fileId) {
        try {
            assetTagService.deleteFileTag(fileId);
            return ApiResponse.ok("删除成功！");
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    @GetMapping("/all/{userId}")
    public ApiResponse<List<FileTagDTO>> getAllFileTag(@PathVariable("userId") String userId) {
        try {
            List<Asset> assets = assetTagService.getAllFileTag(userId);
            List<FileTagDTO> dtos = assets.stream().map(this::toDto).collect(Collectors.toList());
            return ApiResponse.ok(dtos);
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    private FileTagDTO toDto(Asset asset) {
        FileTagDTO dto = new FileTagDTO();
        dto.setFileId(asset.getId().value());
        dto.setFileName(asset.getFileName());
        dto.setType(asset.getTags().stream()
                .filter(t -> t.type() == TagType.TYPE)
                .map(Tag::value)
                .findFirst()
                .orElse(null));
        dto.setLocation(toList(asset.getTags(), TagType.LOCATION));
        dto.setAttr(toList(asset.getTags(), TagType.ATTR));
        dto.setOther(toList(asset.getTags(), TagType.OTHER));
        return dto;
    }

    private List<String> toList(Set<Tag> tags, TagType type) {
        return tags.stream()
                .filter(t -> t.type() == type)
                .map(Tag::value)
                .distinct()
                .collect(Collectors.toList());
    }
}
