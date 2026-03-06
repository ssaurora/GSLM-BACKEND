package com.datascenecontainer.catalog.testdoubles;

import com.datascenecontainer.catalog.domain.model.Catalog;
import com.datascenecontainer.catalog.domain.port.CatalogRepository;
import com.datascenecontainer.catalog.domain.vo.CatalogId;
import com.datascenecontainer.catalog.domain.vo.CatalogName;
import com.datascenecontainer.catalog.domain.vo.UserId;

import java.util.HashMap;
import java.util.Map;

public class InMemoryCatalogRepository implements CatalogRepository {
    private final Map<String, Catalog> store = new HashMap<>();

    @Override
    public Catalog findById(CatalogId id) {
        if (id == null) {
            return null;
        }
        return store.get(id.value());
    }

    @Override
    public Catalog findByUserIdAndParentSentinel(UserId userId, String parentSentinel) {
        if (userId == null || parentSentinel == null) {
            return null;
        }
        for (Catalog c : store.values()) {
            if (userId.value().equals(c.getUserId()) && parentSentinel.equals(c.getParentId())) {
                return c;
            }
        }
        return null;
    }

    @Override
    public boolean existsFolderWithName(UserId userId, CatalogId parentId, CatalogName name) {
        if (userId == null || parentId == null || name == null) {
            return false;
        }
        for (Catalog c : store.values()) {
            if (userId.value().equals(c.getUserId())
                    && parentId.value().equals(c.getParentId())
                    && name.value().equals(c.getName())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void save(Catalog catalog) {
        if (catalog == null) {
            return;
        }
        store.put(catalog.getId(), catalog);
    }

    @Override
    public void deleteById(CatalogId id) {
        if (id == null) {
            return;
        }
        store.remove(id.value());
    }
}

