package com.datascenecontainer.catalog.interfaces;

import com.datascenecontainer.catalog.application.dto.BreadcrumbItem;
import com.datascenecontainer.catalog.application.dto.CatalogChildItem;
import com.datascenecontainer.catalog.application.dto.CatalogDetail;
import com.datascenecontainer.catalog.application.dto.CatalogTreeNode;
import com.datascenecontainer.catalog.application.dto.PageResult;
import com.datascenecontainer.catalog.interfaces.dto.CreateCatalogRequest;

import java.util.List;

public interface CatalogRpcService {
    ApiResponse<String> create(CreateCatalogRequest req);

    ApiResponse<List<CatalogChildItem>> getChildren(String catalogId);

    ApiResponse<PageResult<CatalogChildItem>> getChildrenByPageable(String catalogId, String keyword, Integer pageSize, Integer pageIndex);

    ApiResponse<String> delete(String catalogId);

    ApiResponse<List<CatalogTreeNode>> getOnlyCatalogTree(String rootCatalog);

    ApiResponse<List<CatalogTreeNode>> getCatalogChildrenTree(String rootCatalog);

    ApiResponse<List<BreadcrumbItem>> pwd(String catalogId);

    ApiResponse<String> getCatalogIdByFileIdAndRoot(String rootCatalog, String fileId);

    ApiResponse<String> createWorkflowCatalog(String userId);

    ApiResponse<String> createCustomModelCatalog(String userId);

    ApiResponse<String> getWorkflowModelCatalogId(String userId);

    ApiResponse<CatalogDetail> getWorkflowModelCatalog(String catalogId);
}

