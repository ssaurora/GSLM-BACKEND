package com.datascenecontainer.catalog;

import com.datascenecontainer.catalog.application.CatalogService;
import com.datascenecontainer.catalog.application.dto.CatalogTreeNode;
import com.datascenecontainer.catalog.application.impl.CatalogServiceImpl;
import com.datascenecontainer.catalog.domain.common.ValidationException;
import com.datascenecontainer.catalog.domain.model.Catalog;
import com.datascenecontainer.catalog.domain.model.CatalogNodeRef;
import com.datascenecontainer.catalog.domain.vo.CatalogId;
import com.datascenecontainer.catalog.domain.vo.CatalogName;
import com.datascenecontainer.catalog.domain.vo.NodeType;
import com.datascenecontainer.catalog.domain.vo.UserId;
import com.datascenecontainer.catalog.testdoubles.FixedClock;
import com.datascenecontainer.catalog.testdoubles.InMemoryCatalogRepository;
import com.datascenecontainer.catalog.testdoubles.RecordingFileDeletionService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CatalogUseCaseTest {

    @Test
    void createCatalogEnforcesSiblingUniqueness() {
        InMemoryCatalogRepository repo = new InMemoryCatalogRepository();
        RecordingFileDeletionService fileDeletion = new RecordingFileDeletionService();
        FixedClock clock = new FixedClock(Instant.parse("2026-01-01T00:00:00Z"));
        CatalogService service = new CatalogServiceImpl(repo, fileDeletion, clock);

        Catalog root = Catalog.create(new CatalogId("root"), new UserId("u1"), new CatalogName("MyData"), new CatalogId("-1"), 0, null, clock.now());
        repo.save(root);

        String id1 = service.createCatalog("u1", "root", "A", null);
        assertNotNull(id1);

        assertThrows(ValidationException.class, () -> service.createCatalog("u1", "root", "A", null));
    }

    @Test
    void catalogTreeWrapsUserRoot() {
        InMemoryCatalogRepository repo = new InMemoryCatalogRepository();
        RecordingFileDeletionService fileDeletion = new RecordingFileDeletionService();
        FixedClock clock = new FixedClock(Instant.parse("2026-01-01T00:00:00Z"));
        CatalogService service = new CatalogServiceImpl(repo, fileDeletion, clock);

        Catalog root = Catalog.create(new CatalogId("root"), new UserId("u1"), new CatalogName("MyData"), new CatalogId("-1"), 0, null, clock.now());
        repo.save(root);

        String folderId = service.createCatalog("u1", "root", "Folder1", null);
        assertNotNull(folderId);

        Catalog rootReloaded = repo.findById(new CatalogId("root"));
        rootReloaded.addChild(new CatalogNodeRef("file1", new CatalogName("f.txt"), NodeType.FILE, clock.now(), 1L), clock.now());
        repo.save(rootReloaded);

        List<CatalogTreeNode> tree = service.getCatalogChildrenTree("root");
        assertEquals(1, tree.size());
        assertEquals("MyData", tree.get(0).getLabel());
        assertEquals("folder", tree.get(0).getType());
        assertNotNull(tree.get(0).getChildren());
        assertEquals(2, tree.get(0).getChildren().size());
    }

    @Test
    void deleteRecursivelyDeletesFilesViaPort() {
        InMemoryCatalogRepository repo = new InMemoryCatalogRepository();
        RecordingFileDeletionService fileDeletion = new RecordingFileDeletionService();
        FixedClock clock = new FixedClock(Instant.parse("2026-01-01T00:00:00Z"));
        CatalogService service = new CatalogServiceImpl(repo, fileDeletion, clock);

        Catalog root = Catalog.create(new CatalogId("root"), new UserId("u1"), new CatalogName("MyData"), new CatalogId("-1"), 0, null, clock.now());
        repo.save(root);

        String folderId = service.createCatalog("u1", "root", "Folder1", null);
        Catalog folder = repo.findById(new CatalogId(folderId));
        folder.addChild(new CatalogNodeRef("file1", new CatalogName("f.txt"), NodeType.FILE, clock.now(), 1L), clock.now());
        repo.save(folder);

        Catalog rootReloaded = repo.findById(new CatalogId("root"));
        rootReloaded.removeChildById(folderId, clock.now());
        rootReloaded.addChild(new CatalogNodeRef(folderId, new CatalogName("Folder1"), NodeType.FOLDER, clock.now(), null), clock.now());
        repo.save(rootReloaded);

        service.deleteCatalog(folderId);

        assertNull(repo.findById(new CatalogId(folderId)));
        assertEquals(1, fileDeletion.calls().size());
        assertEquals("file1", fileDeletion.calls().get(0).fileId);
    }
}

