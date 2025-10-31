package com.assettransfer.repository;

import com.assettransfer.model.TransferLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransferLogRepository extends JpaRepository<TransferLog, Long> {
    List<TransferLog> findByAsset_AssetIdOrderByTimestampDesc(Long assetId);
    List<TransferLog> findByPerformedBy_UserId(Long userId);
}