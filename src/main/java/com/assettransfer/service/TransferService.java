package com.assettransfer.service;

import com.assettransfer.dto.StatusUpdateDto;
import com.assettransfer.dto.TransferRequestDto;
import com.assettransfer.model.*;
import com.assettransfer.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TransferService {
    private final TransferRequestRepository transferRequestRepository;
    private final TransferLogRepository transferLogRepository;
    private final AssetRepository assetRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional
    public TransferRequest createTransferRequest(TransferRequestDto dto) {
        Asset asset = assetRepository.findById(dto.getAssetId())
            .orElseThrow(() -> new RuntimeException("Asset not found"));
        
        if (asset.getStatus() != Asset.Status.AVAILABLE) {
            throw new RuntimeException("Asset is not available for transfer");
        }

        User requester = userRepository.findById(dto.getRequestedBy())
            .orElseThrow(() -> new RuntimeException("User not found"));

        // Additional Security: Validate requester permissions
        // Allow employees to request any available asset, but managers/admins can request any asset
        if (requester.getRole() == User.Role.EMPLOYEE && asset.getStatus() != Asset.Status.AVAILABLE) {
            throw new RuntimeException("Access Denied: Employees can only request available assets");
        }

        TransferRequest request = new TransferRequest();
        request.setAsset(asset);
        request.setRequestedBy(requester);
        request.setFromLocation(asset.getLocation());
        request.setToLocation(dto.getToLocation());
        request.setRemarks(dto.getRemarks());

        TransferRequest savedRequest = transferRequestRepository.save(request);

        // Create log entry
        createTransferLog(asset, "REQUESTED", requester, "Transfer request created");

        // Create notification for requester
        notificationService.createNotification(
            requester,
            "Transfer Request Submitted",
            "Your request for " + asset.getName() + " has been submitted for approval.",
            "INFO"
        );

        return savedRequest;
    }

    @Transactional
    public TransferRequest updateRequestStatus(Long requestId, StatusUpdateDto dto) {
        TransferRequest request = transferRequestRepository.findById(requestId)
            .orElseThrow(() -> new RuntimeException("Transfer request not found"));

        User approver = userRepository.findById(dto.getApprovedBy())
            .orElseThrow(() -> new RuntimeException("Approver not found"));

        // Backend Role Validation - Only MANAGER and ADMIN can approve/reject
        if (approver.getRole() != User.Role.MANAGER && approver.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("Access Denied: Only MANAGER or ADMIN can approve/reject transfer requests");
        }

        TransferRequest.RequestStatus status = TransferRequest.RequestStatus.valueOf(dto.getStatus().toUpperCase());
        request.setRequestStatus(status);
        request.setApprovedBy(approver);
        request.setApprovedAt(LocalDateTime.now());
        request.setRemarks(dto.getRemarks());

        if (status == TransferRequest.RequestStatus.APPROVED) {
            Asset asset = request.getAsset();
            asset.setStatus(Asset.Status.IN_TRANSFER);
            asset.setLocation(request.getToLocation());
            assetRepository.save(asset);
            createTransferLog(asset, "APPROVED", approver, "Transfer request approved");
            
            // Create notification for requester
            notificationService.createNotification(
                request.getRequestedBy(),
                "Transfer Request Approved",
                "Your request for " + asset.getName() + " has been approved by " + approver.getName() + ".",
                "SUCCESS"
            );
        } else {
            createTransferLog(request.getAsset(), "REJECTED", approver, "Transfer request rejected");
            
            // Create notification for requester
            notificationService.createNotification(
                request.getRequestedBy(),
                "Transfer Request Rejected",
                "Your request for " + request.getAsset().getName() + " has been rejected by " + approver.getName() + ".",
                "ERROR"
            );
        }

        return transferRequestRepository.save(request);
    }

    public List<TransferRequest> getAllTransferRequests() {
        return transferRequestRepository.findAll();
    }

    public Optional<TransferRequest> getTransferRequestById(Long id) {
        return transferRequestRepository.findById(id);
    }

    public List<TransferRequest> getTransferRequestsByUser(Long userId) {
        return transferRequestRepository.findByRequestedBy_UserId(userId);
    }

    public List<TransferLog> getTransferLogsByAsset(Long assetId) {
        return transferLogRepository.findByAsset_AssetIdOrderByTimestampDesc(assetId);
    }

    private void createTransferLog(Asset asset, String action, User performedBy, String remarks) {
        TransferLog log = new TransferLog();
        log.setAsset(asset);
        log.setAction(action);
        log.setPerformedBy(performedBy);
        log.setRemarks(remarks);
        transferLogRepository.save(log);
    }

    public List<TransferRequest> getTransferRequestsByStatus(TransferRequest.RequestStatus status) {
        return transferRequestRepository.findByRequestStatus(status);
    }

    public List<TransferRequest> getTransferRequestsByDateRange(LocalDateTime start, LocalDateTime end) {
        return transferRequestRepository.findByRequestedAtBetween(start, end);
    }
}