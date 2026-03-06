package com.gslm.geospatial.infrastructure.adapter;

import cn.hutool.core.util.IdUtil;
import com.gslm.geospatial.domain.adapter.CatalogServicePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MockCatalogService implements CatalogServicePort {

    @Override
    public String createDirectory(String parentId, String name, String userId) {
        log.info("Mock creating directory: {} under {} for user {}", name, parentId, userId);
        return IdUtil.randomUUID();
    }

    @Override
    public String getCatalogPath(String catalogId) {
        return "/mock/path/" + catalogId;
    }

    @Override
    public void delete(String catalogId) {
        log.info("Mock deleting catalog: {}", catalogId);
    }
}
