package com.datascenecontainer.catalog.application.impl;

import com.datascenecontainer.catalog.application.CatalogService;
import com.datascenecontainer.catalog.application.dto.BreadcrumbItem;
import com.datascenecontainer.catalog.application.dto.CatalogChildItem;
import com.datascenecontainer.catalog.application.dto.CatalogDetail;
import com.datascenecontainer.catalog.application.dto.CatalogTreeNode;
import com.datascenecontainer.catalog.application.dto.PageResult;
import com.datascenecontainer.catalog.domain.common.NotFoundException;
import com.datascenecontainer.catalog.domain.common.ValidationException;
import com.datascenecontainer.catalog.domain.model.Catalog;
import com.datascenecontainer.catalog.domain.model.CatalogNodeRef;
import com.datascenecontainer.catalog.domain.port.CatalogRepository;
import com.datascenecontainer.catalog.domain.port.Clock;
import com.datascenecontainer.catalog.domain.port.FileDeletionService;
import com.datascenecontainer.catalog.domain.vo.CatalogId;
import com.datascenecontainer.catalog.domain.vo.CatalogName;
import com.datascenecontainer.catalog.domain.vo.NodeType;
import com.datascenecontainer.catalog.domain.vo.SystemCatalogType;
import com.datascenecontainer.catalog.domain.vo.UserId;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CatalogServiceImpl implements CatalogService {
    private final CatalogRepository catalogRepository;
    private final FileDeletionService fileDeletionService;
    private final Clock clock;

    public CatalogServiceImpl(CatalogRepository catalogRepository, FileDeletionService fileDeletionService, Clock clock) {
        this.catalogRepository = catalogRepository;
        this.fileDeletionService = fileDeletionService;
        this.clock = clock;
    }

    @Override
    public String createCatalog(String userId, String parentCatalogId, String catalogName, String taskId) {
        Instant now = clock.now();
        UserId uid = new UserId(userId);
        CatalogId parentId = new CatalogId(parentCatalogId);
        Catalog parent = catalogRepository.findById(parentId);
        if (parent == null) {
            throw new NotFoundException("未找到载体目录！");
        }

        CatalogName name = new CatalogName(catalogName);
        boolean exists = catalogRepository.existsFolderWithName(uid, parentId, name);
        if (exists) {
            throw new ValidationException("创建目录失败！存在同名目录，请确保同级目录名唯一！");
        }

        String newId = UUID.randomUUID().toString();
        Catalog catalog = Catalog.create(new CatalogId(newId), uid, name, parentId, parent.level() + 1, taskId, now);
        catalogRepository.save(catalog);

        parent.addChild(new CatalogNodeRef(newId, name, NodeType.FOLDER, now, null), now);
        catalogRepository.save(parent);

        return newId;
    }

    @Override
    public List<CatalogChildItem> getChildren(String catalogId) {
        Catalog catalog = catalogRepository.findById(new CatalogId(catalogId));
        if (catalog == null) {
            throw new NotFoundException("不存在此目录");
        }
        return toChildItems(catalog.children());
    }

    @Override
    public PageResult<CatalogChildItem> getChildrenByPageable(String catalogId, String keyword, int pageSize, int pageIndex) {
        Catalog catalog = catalogRepository.findById(new CatalogId(catalogId));
        if (catalog == null) {
            throw new NotFoundException("不存在此目录");
        }

        String kw = keyword == null ? null : keyword.trim();
        List<CatalogNodeRef> children = catalog.children();
        List<CatalogNodeRef> filtered = children.stream()
                .filter(it -> kw == null || kw.isEmpty() || it.name().value().contains(kw))
                .sorted(Comparator.comparing(it -> it.name().value()))
                .collect(Collectors.toList());

        List<CatalogNodeRef> folders = filtered.stream().filter(it -> it.type() == NodeType.FOLDER).collect(Collectors.toList());
        List<CatalogNodeRef> nonFolders = filtered.stream().filter(it -> it.type() != NodeType.FOLDER).collect(Collectors.toList());
        List<CatalogNodeRef> ordered = new ArrayList<>(folders);
        ordered.addAll(nonFolders);

        int safePageSize = pageSize <= 0 ? 10 : pageSize;
        int safePageIndex = pageIndex <= 0 ? 1 : pageIndex;
        int from = (safePageIndex - 1) * safePageSize;
        if (from >= ordered.size()) {
            from = ordered.size();
        }
        int to = Math.min(from + safePageSize, ordered.size());
        List<CatalogChildItem> body = toChildItems(ordered.subList(from, to));

        PageResult<CatalogChildItem> page = new PageResult<>();
        page.setBody(body);
        page.setCount(filtered.size());
        page.setPageNum((int) Math.ceil((double) filtered.size() / safePageSize));
        return page;
    }

    @Override
    public void deleteCatalog(String catalogId) {
        deleteByRecursion(new CatalogId(catalogId));
    }

    private void deleteByRecursion(CatalogId catalogId) {
        Catalog catalog = catalogRepository.findById(catalogId);
        if (catalog == null) {
            return;
        }

        List<CatalogNodeRef> children = catalog.children();
        if (children == null || children.isEmpty()) {
            deleteEmptyCatalog(catalogId, catalog.parentId());
            return;
        }

        for (CatalogNodeRef child : children) {
            if (child.type() == NodeType.FOLDER) {
                deleteByRecursion(new CatalogId(child.id()));
            } else {
                fileDeletionService.delete(catalog.getUserId(), catalog.getId(), child.id());
            }
        }

        deleteEmptyCatalog(catalogId, catalog.parentId());
    }

    private void deleteEmptyCatalog(CatalogId catalogId, CatalogId parentId) {
        if ("-1".equals(parentId.value())) {
            return;
        }

        Catalog parent = catalogRepository.findById(parentId);
        if (parent != null) {
            parent.removeChildById(catalogId.value(), clock.now());
            catalogRepository.save(parent);
        }
        catalogRepository.deleteById(catalogId);
    }

    @Override
    public List<CatalogTreeNode> getOnlyCatalogTree(String rootCatalogId) {
        Catalog root = catalogRepository.findById(new CatalogId(rootCatalogId));
        if (root == null) {
            throw new NotFoundException("Root catalog not found");
        }
        CatalogTreeNode node = new CatalogTreeNode()
                .setId(root.getId())
                .setCatalogId(root.getParentId())
                .setLabel(root.getName())
                .setType(NodeType.FOLDER.toLegacyType())
                .setChildren(recursionFolders(root.getId()));
        return Collections.singletonList(node);
    }

    private List<CatalogTreeNode> recursionFolders(String catalogId) {
        Catalog catalog = catalogRepository.findById(new CatalogId(catalogId));
        if (catalog == null) {
            return null;
        }
        if (catalog.children() == null || catalog.children().isEmpty()) {
            return null;
        }
        List<CatalogTreeNode> items = new ArrayList<>();
        for (CatalogNodeRef child : catalog.children()) {
            if (child.type() == NodeType.FOLDER) {
                CatalogTreeNode node = new CatalogTreeNode()
                        .setId(child.id())
                        .setLabel(child.name().value())
                        .setCatalogId(catalog.getId())
                        .setType(NodeType.FOLDER.toLegacyType())
                        .setChildren(recursionFolders(child.id()));
                items.add(node);
            }
        }
        return items;
    }

    @Override
    public List<CatalogTreeNode> getCatalogChildrenTree(String rootCatalogId) {
        Catalog root = catalogRepository.findById(new CatalogId(rootCatalogId));
        if (root == null) {
            throw new NotFoundException("Root catalog not found");
        }

        List<CatalogTreeNode> children = recursionAll(root.getId());
        if ("-1".equals(root.getParentId()) && (root.taskId() == null || root.taskId().trim().isEmpty())) {
            CatalogTreeNode node = new CatalogTreeNode()
                    .setId(root.getId())
                    .setLabel(SystemCatalogType.USER_ROOT.defaultName())
                    .setChildren(children)
                    .setCatalogId("-1")
                    .setType(NodeType.FOLDER.toLegacyType());
            return Collections.singletonList(node);
        }
        return children;
    }

    private List<CatalogTreeNode> recursionAll(String catalogId) {
        Catalog catalog = catalogRepository.findById(new CatalogId(catalogId));
        if (catalog == null) {
            return new ArrayList<>();
        }
        if (catalog.children() == null || catalog.children().isEmpty()) {
            return null;
        }
        List<CatalogTreeNode> items = new ArrayList<>();
        for (CatalogNodeRef child : catalog.children()) {
            CatalogTreeNode node = new CatalogTreeNode()
                    .setId(child.id())
                    .setLabel(child.name().value())
                    .setCatalogId(catalog.getId())
                    .setType(child.type().toLegacyType());
            if (child.type() == NodeType.FOLDER) {
                node.setChildren(recursionAll(child.id()));
            }
            items.add(node);
        }
        return items;
    }

    @Override
    public List<BreadcrumbItem> pwd(String catalogId) {
        Catalog catalog = catalogRepository.findById(new CatalogId(catalogId));
        if (catalog == null) {
            throw new NotFoundException("不存在此目录");
        }
        List<BreadcrumbItem> path = new ArrayList<>();
        Catalog cur = catalog;
        while (true) {
            path.add(0, new BreadcrumbItem(cur.getId(), cur.getName()));
            Catalog parent = catalogRepository.findById(cur.parentId());
            if (parent == null) {
                break;
            }
            cur = parent;
        }
        return path;
    }

    @Override
    public String getCatalogIdByFileIdAndRoot(String rootCatalogId, String fileId) {
        return dfs(rootCatalogId, fileId);
    }

    private String dfs(String catalogId, String targetId) {
        Catalog catalog = catalogRepository.findById(new CatalogId(catalogId));
        if (catalog == null || catalog.children() == null) {
            return null;
        }
        for (CatalogNodeRef child : catalog.children()) {
            if (child.id().equals(targetId)) {
                return catalogId;
            }
            if (child.type() == NodeType.FOLDER) {
                String res = dfs(child.id(), targetId);
                if (res != null) {
                    return res;
                }
            }
        }
        return null;
    }

    @Override
    public void createWorkflowModelCatalog(String userId) {
        ensureSystemCatalog(userId, SystemCatalogType.WORKFLOW_MODEL);
    }

    @Override
    public void createCustomModelCatalog(String userId) {
        ensureSystemCatalog(userId, SystemCatalogType.CUSTOM_MODEL);
    }

    private void ensureSystemCatalog(String userId, SystemCatalogType type) {
        UserId uid = new UserId(userId);
        Catalog existing = catalogRepository.findByUserIdAndParentSentinel(uid, type.parentSentinel());
        if (existing != null) {
            return;
        }
        Instant now = clock.now();
        Catalog catalog = Catalog.create(
                new CatalogId(UUID.randomUUID().toString()),
                uid,
                new CatalogName(type.defaultName()),
                new CatalogId(type.parentSentinel()),
                0,
                null,
                now
        );
        catalogRepository.save(catalog);
    }

    @Override
    public String getWorkflowModelCatalogId(String userId) {
        UserId uid = new UserId(userId);
        Catalog catalog = catalogRepository.findByUserIdAndParentSentinel(uid, SystemCatalogType.WORKFLOW_MODEL.parentSentinel());
        if (catalog == null) {
            throw new NotFoundException("未找到载体目录！");
        }
        return catalog.getId();
    }

    @Override
    public CatalogDetail getCatalog(String catalogId) {
        Catalog catalog = catalogRepository.findById(new CatalogId(catalogId));
        if (catalog == null) {
            throw new NotFoundException("未找到目标载体目录！");
        }
        CatalogDetail detail = new CatalogDetail();
        detail.setId(catalog.getId());
        detail.setUserId(catalog.getUserId());
        detail.setName(catalog.getName());
        detail.setTotal(catalog.getTotal());
        detail.setLevel(catalog.getLevel());
        detail.setParent(catalog.getParentId());
        detail.setChildren(toChildItems(catalog.children()));
        detail.setCreatedAt(catalog.getCreatedAt());
        detail.setUpdatedAt(catalog.getUpdatedAt());
        detail.setTaskId(catalog.getTaskId());
        return detail;
    }

    private List<CatalogChildItem> toChildItems(List<CatalogNodeRef> refs) {
        if (refs == null) {
            return Collections.emptyList();
        }
        List<CatalogChildItem> items = new ArrayList<>();
        for (CatalogNodeRef ref : refs) {
            CatalogChildItem item = new CatalogChildItem();
            item.setId(ref.id());
            item.setName(ref.name().value());
            item.setType(ref.type().toLegacyType());
            item.setUpdatedAt(ref.updatedAt());
            item.setSize(ref.size());
            items.add(item);
        }
        return items;
    }
}
