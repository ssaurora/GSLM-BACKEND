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
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping(value = "/dsc-catalog")
public class CatalogController implements CatalogApi {
    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @Override
    @PostMapping
    public ApiResponse<String> create(@Valid @RequestBody CreateCatalogRequest req, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ApiResponse.fail(bindingResult.getFieldError().getDefaultMessage());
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
    @GetMapping("/getChildren/{catalogId}")
    public ApiResponse<List<CatalogChildItem>> getChildren(@PathVariable("catalogId") String catalogId) {
        try {
            return ApiResponse.ok(catalogService.getChildren(catalogId));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    @GetMapping("/getChildrenByPageable/{catalogId}/{pageSize}/{pageIndex}")
    public ApiResponse<PageResult<CatalogChildItem>> getChildrenByPageable(@PathVariable("catalogId") String catalogId,
                                                                           @RequestParam(value = "keyword", required = false) String keyword,
                                                                           @PathVariable("pageSize") Integer pageSize,
                                                                           @PathVariable("pageIndex") Integer pageIndex) {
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

    @DeleteMapping("/delete/{catalogId}")
    public ApiResponse<String> delete(@PathVariable("catalogId") String catalogId) {
        try {
            catalogService.deleteCatalog(catalogId);
            return ApiResponse.ok("删除成功！");
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @GetMapping(value = "/getOnlyCatalogTree/{rootCatalog}")
    public ApiResponse<List<CatalogTreeNode>> getOnlyCatalogTree(@PathVariable("rootCatalog") String rootCatalog) {
        try {
            return ApiResponse.ok(catalogService.getOnlyCatalogTree(rootCatalog));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @Override
    @GetMapping(value = "/getCatalogChildrenTree/{rootCatalog}")
    public ApiResponse<List<CatalogTreeNode>> getCatalogChildrenTree(@PathVariable("rootCatalog") String rootCatalog) {
        try {
            return ApiResponse.ok(catalogService.getCatalogChildrenTree(rootCatalog));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @GetMapping(value = "/pwd/{catalogId}")
    public ApiResponse<List<BreadcrumbItem>> pwd(@PathVariable("catalogId") String catalogId) {
        try {
            return ApiResponse.ok(catalogService.pwd(catalogId));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @GetMapping(value = "/getCatalogIdByFileIdAndRoot/{rootCatalog}/{fileId}")
    public ApiResponse<String> getCatalogIdByFileIdAndRoot(@PathVariable("rootCatalog") String rootCatalog,
                                                           @PathVariable("fileId") String fileId) {
        try {
            return ApiResponse.ok(catalogService.getCatalogIdByFileIdAndRoot(rootCatalog, fileId));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @PostMapping(value = "/createWorkflowModelCatalog/{userId}")
    public ApiResponse<String> createWorkflowCatalog(@PathVariable("userId") String userId) {
        try {
            catalogService.createWorkflowModelCatalog(userId);
            return ApiResponse.ok("OK");
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @PostMapping(value = "/createCustomModelCatalog/{userId}")
    public ApiResponse<String> createCustomModelCatalog(@PathVariable("userId") String userId) {
        try {
            catalogService.createCustomModelCatalog(userId);
            return ApiResponse.ok("OK");
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @GetMapping(value = "getWorkflowModelCatalogId/{userId}")
    public ApiResponse<String> getWorkflowModelCatalogId(@PathVariable("userId") String userId) {
        try {
            return ApiResponse.ok(catalogService.getWorkflowModelCatalogId(userId));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }

    @GetMapping(value = "/getWorkflowModelCatalog/{catalogId}")
    public ApiResponse<CatalogDetail> getWorkflowModelCatalog(@PathVariable("catalogId") String catalogId) {
        try {
            return ApiResponse.ok(catalogService.getCatalog(catalogId));
        } catch (NotFoundException | ForbiddenException | ValidationException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("Internal system error: " + e.getMessage());
        }
    }
}
