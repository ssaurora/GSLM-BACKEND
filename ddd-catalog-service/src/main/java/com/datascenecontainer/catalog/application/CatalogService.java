package com.datascenecontainer.catalog.application;

import com.datascenecontainer.catalog.application.dto.BreadcrumbItem;
import com.datascenecontainer.catalog.application.dto.CatalogChildItem;
import com.datascenecontainer.catalog.application.dto.CatalogDetail;
import com.datascenecontainer.catalog.application.dto.CatalogTreeNode;
import com.datascenecontainer.catalog.application.dto.PageResult;

import java.util.List;

public interface CatalogService {
    String createCatalog(String userId, String parentCatalogId, String catalogName, String taskId);

    List<CatalogChildItem> getChildren(String catalogId);

    PageResult<CatalogChildItem> getChildrenByPageable(String catalogId, String keyword, int pageSize, int pageIndex);

    void deleteCatalog(String catalogId);

    List<CatalogTreeNode> getOnlyCatalogTree(String rootCatalogId);

    List<CatalogTreeNode> getCatalogChildrenTree(String rootCatalogId);

    List<BreadcrumbItem> pwd(String catalogId);

    String getCatalogIdByFileIdAndRoot(String rootCatalogId, String fileId);

    void createWorkflowModelCatalog(String userId);

    void createCustomModelCatalog(String userId);

    String getWorkflowModelCatalogId(String userId);

    CatalogDetail getCatalog(String catalogId);
}

