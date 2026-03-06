package com.datascenecontainer.catalog.interfaces;

import com.datascenecontainer.catalog.application.dto.CatalogChildItem;
import com.datascenecontainer.catalog.application.dto.CatalogTreeNode;
import com.datascenecontainer.catalog.application.dto.PageResult;
import com.datascenecontainer.catalog.interfaces.dto.CreateCatalogRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.BindingResult;

import java.util.List;

@Tag(name = "CatalogService", description = "目录服务 - 提供目录的增删改查及树形结构获取")
public interface CatalogApi {

    @Operation(summary = "创建目录", description = "创建新的目录节点")
    ApiResponse<String> create(
            @Parameter(description = "创建目录请求", required = true) CreateCatalogRequest req,
            @Parameter(hidden = true) BindingResult bindingResult
    );

    @Operation(summary = "获取子目录", description = "根据目录ID获取其直接子项")
    ApiResponse<List<CatalogChildItem>> getChildren(
            @Parameter(description = "目录ID", required = true) String catalogId
    );

    @Operation(summary = "分页获取子目录", description = "分页查询指定目录下的子项")
    ApiResponse<PageResult<CatalogChildItem>> getChildrenByPageable(
            @Parameter(description = "目录ID", required = true) String catalogId,
            @Parameter(description = "搜索关键字") String keyword,
            @Parameter(description = "每页数量") Integer pageSize,
            @Parameter(description = "当前页码") Integer pageIndex
    );

    @Operation(summary = "删除目录", description = "根据目录ID删除目录")
    ApiResponse<String> delete(
            @Parameter(description = "目录ID", required = true) String catalogId
    );

    @Operation(summary = "获取仅目录树", description = "获取指定根目录下的纯目录结构树")
    ApiResponse<List<CatalogTreeNode>> getOnlyCatalogTree(
            @Parameter(description = "根目录ID", required = true) String rootCatalog
    );

    @Operation(summary = "获取子目录树", description = "获取指定根目录下的完整子目录树")
    ApiResponse<List<CatalogTreeNode>> getCatalogChildrenTree(
            @Parameter(description = "根目录ID", required = true) String rootCatalog
    );
}
