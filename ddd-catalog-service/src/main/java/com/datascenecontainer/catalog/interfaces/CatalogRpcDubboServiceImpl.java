package com.datascenecontainer.catalog.interfaces;

import com.datascenecontainer.catalog.application.CatalogService;
import com.datascenecontainer.catalog.application.dto.BreadcrumbItem;
import com.datascenecontainer.catalog.application.dto.CatalogChildItem;
import com.datascenecontainer.catalog.application.dto.CatalogDetail;
import com.datascenecontainer.catalog.application.dto.CatalogTreeNode;
import com.datascenecontainer.catalog.application.dto.PageResult;
import com.datascenecontainer.catalog.domain.common.ForbiddenException;
import com.datascenecontainer.catalog.domain.common.NotFoundException;
import com.datascenecontainer.catalog.domain.common.ValidationException;
import com.datascenecontainer.catalog.interfaces.dto.CreateCatalogRequest;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Component;

import java.util.List;

@DubboService(version = "1.0.0")
@Component
public class CatalogRpcDubboServiceImpl implements CatalogRpcService {
    private final CatalogService catalogService;

    public CatalogRpcDubboServiceImpl(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @Override
    public ApiResponse<String> create(CreateCatalogRequest req) {
        if (req == null) {
            return ApiResponse.fail("请求体不能为空");
        }
        if (req.getUserId() == null || req.getUserId().trim().isEmpty()) {
            return ApiResponse.fail("userId不能为空");
        }
        if (req.getParentCatalogId() == null || req.getParentCatalogId().trim().isEmpty()) {
            return ApiResponse.fail("parentCatalogId不能为空");
        }
        if (req.getCatalogName() == null || req.getCatalogName().trim().isEmpty()) {
            return ApiResponse.fail("catalogName不能为空");
        }
        try {
            String id = catalogService.createCatalog(req.getUserId(), req.getParentCatalogId(), req.getCatalogName(), req.getTaskId());
            return ApiResponse.ok(id);
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<List<CatalogChildItem>> getChildren(String catalogId) {
        try {
            return ApiResponse.ok(catalogService.getChildren(catalogId));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<PageResult<CatalogChildItem>> getChildrenByPageable(String catalogId, String keyword, Integer pageSize, Integer pageIndex) {
        try {
            int ps = pageSize == null ? 10 : pageSize;
            int pi = pageIndex == null ? 1 : pageIndex;
            return ApiResponse.ok(catalogService.getChildrenByPageable(catalogId, keyword, ps, pi));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<String> delete(String catalogId) {
        try {
            catalogService.deleteCatalog(catalogId);
            return ApiResponse.ok("删除成功！");
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<List<CatalogTreeNode>> getOnlyCatalogTree(String rootCatalog) {
        try {
            return ApiResponse.ok(catalogService.getOnlyCatalogTree(rootCatalog));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<List<CatalogTreeNode>> getCatalogChildrenTree(String rootCatalog) {
        try {
            return ApiResponse.ok(catalogService.getCatalogChildrenTree(rootCatalog));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<List<BreadcrumbItem>> pwd(String catalogId) {
        try {
            return ApiResponse.ok(catalogService.pwd(catalogId));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<String> getCatalogIdByFileIdAndRoot(String rootCatalog, String fileId) {
        try {
            return ApiResponse.ok(catalogService.getCatalogIdByFileIdAndRoot(rootCatalog, fileId));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<String> createWorkflowCatalog(String userId) {
        try {
            catalogService.createWorkflowModelCatalog(userId);
            return ApiResponse.ok("OK");
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<String> createCustomModelCatalog(String userId) {
        try {
            catalogService.createCustomModelCatalog(userId);
            return ApiResponse.ok("OK");
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<String> getWorkflowModelCatalogId(String userId) {
        try {
            return ApiResponse.ok(catalogService.getWorkflowModelCatalogId(userId));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse<CatalogDetail> getWorkflowModelCatalog(String catalogId) {
        try {
            return ApiResponse.ok(catalogService.getCatalog(catalogId));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }
}

