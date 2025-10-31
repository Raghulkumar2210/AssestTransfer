package com.assettransfer.service;

import com.assettransfer.model.Asset;
import com.assettransfer.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AssetService {
    private final AssetRepository assetRepository;

    public Asset createAsset(Asset asset) {
        return assetRepository.save(asset);
    }

    public List<Asset> getAllAssets() {
        return assetRepository.findAll();
    }

    public Optional<Asset> getAssetById(Long id) {
        return assetRepository.findById(id);
    }

    public List<Asset> getAssetsByStatus(Asset.Status status) {
        return assetRepository.findByStatus(status);
    }

    public List<Map<String, Object>> getAssetStatusReport() {
        return assetRepository.getAssetStatusReport();
    }

    public Asset updateAssetStatus(Long assetId, Asset.Status status) {
        Asset asset = assetRepository.findById(assetId)
            .orElseThrow(() -> new RuntimeException("Asset not found"));
        asset.setStatus(status);
        return assetRepository.save(asset);
    }

    public List<Asset> searchAssets(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllAssets();
        }
        return assetRepository.findByNameContainingIgnoreCaseOrTypeContainingIgnoreCase(searchTerm, searchTerm);
    }
}