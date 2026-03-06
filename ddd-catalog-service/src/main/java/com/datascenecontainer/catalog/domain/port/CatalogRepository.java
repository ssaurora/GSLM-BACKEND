package com.datascenecontainer.catalog.domain.port;

import com.datascenecontainer.catalog.domain.model.Catalog;
import com.datascenecontainer.catalog.domain.vo.CatalogId;
import com.datascenecontainer.catalog.domain.vo.CatalogName;
import com.datascenecontainer.catalog.domain.vo.UserId;

public interface CatalogRepository {
    Catalog findById(CatalogId id);

    Catalog findByUserIdAndParentSentinel(UserId userId, String parentSentinel);

    boolean existsFolderWithName(UserId userId, CatalogId parentId, CatalogName name);

    void save(Catalog catalog);

    void deleteById(CatalogId id);
}
