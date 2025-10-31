package com.assettransfer.repository;

import com.assettransfer.model.TransferRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransferRequestRepository extends JpaRepository<TransferRequest, Long> {
    List<TransferRequest> findByRequestedBy_UserId(Long userId);
    List<TransferRequest> findByRequestStatus(TransferRequest.RequestStatus status);
    List<TransferRequest> findByAsset_AssetId(Long assetId);
    List<TransferRequest> findByRequestedAtBetween(LocalDateTime start, LocalDateTime end);
    List<TransferRequest> findByRequestStatusAndRequestedAtBetween(TransferRequest.RequestStatus status, LocalDateTime start, LocalDateTime end);
}