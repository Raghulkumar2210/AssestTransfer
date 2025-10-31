package com.assettransfer.repository;

import com.assettransfer.model.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Long> {
    List<Asset> findByStatus(Asset.Status status);
    List<Asset> findByType(String type);
    List<Asset> findByLocation(String location);
    List<Asset> findByNameContainingIgnoreCase(String name);
    List<Asset> findByTypeContainingIgnoreCase(String type);
    List<Asset> findByNameContainingIgnoreCaseOrTypeContainingIgnoreCase(String name, String type);
    
    @Query("SELECT a.status as status, COUNT(a) as count FROM Asset a GROUP BY a.status")
    List<Map<String, Object>> getAssetStatusReport();
}