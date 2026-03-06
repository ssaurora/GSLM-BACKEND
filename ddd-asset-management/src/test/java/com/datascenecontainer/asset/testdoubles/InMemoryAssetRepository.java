package com.datascenecontainer.asset.testdoubles;

import com.datascenecontainer.asset.domain.model.Asset;
import com.datascenecontainer.asset.domain.port.AssetRepository;
import com.datascenecontainer.asset.domain.vo.AssetId;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryAssetRepository implements AssetRepository {
    private final Map<String, Asset> store = new ConcurrentHashMap<>();

    @Override
    public Asset find(AssetId id) {
        if (id == null) {
            return null;
        }
        return store.get(id.value());
    }

    @Override
    public void save(Asset asset) {
        if (asset == null || asset.getId() == null) {
            return;
        }
        store.put(asset.getId().value(), asset);
    }

    @Override
    public List<Asset> findByCreatedUser(String createdUser) {
        if (createdUser == null || createdUser.trim().isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return store.values().stream()
                .filter(a -> createdUser.equals(a.getCreatedUser()))
                .collect(Collectors.toList());
    }
}
