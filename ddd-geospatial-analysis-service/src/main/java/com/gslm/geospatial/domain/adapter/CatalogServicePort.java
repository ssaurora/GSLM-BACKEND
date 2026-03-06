package com.gslm.geospatial.domain.adapter;

public interface CatalogServicePort {
    /**
     * Creates a directory in the catalog system.
     * @param parentId Parent catalog ID
     * @param name Directory name
     * @param userId Owner ID
     * @return The created catalog ID
     */
    String createDirectory(String parentId, String name, String userId);

    /**
     * Gets the full path for a catalog ID.
     * @param catalogId Catalog ID
     * @return Full path
     */
    String getCatalogPath(String catalogId);

    void delete(String catalogId);
}
