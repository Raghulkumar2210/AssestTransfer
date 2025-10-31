package com.assettransfer.controller;

import com.assettransfer.dto.StatusUpdateDto;
import com.assettransfer.dto.TransferRequestDto;

import com.assettransfer.model.TransferRequest;
import com.assettransfer.service.TransferService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/transfer-requests")
@RequiredArgsConstructor
public class TransferController {
    private final TransferService transferService;

    @PostMapping
    public ResponseEntity<String> createTransferRequest(@Valid @RequestBody TransferRequestDto dto) {
        try {
            TransferRequest request = transferService.createTransferRequest(dto);
            return new ResponseEntity<>("Transfer request created successfully with ID: " + request.getRequestId(), HttpStatus.CREATED);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Access Denied")) {
                return new ResponseEntity<>(e.getMessage(), HttpStatus.FORBIDDEN);
            }
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public ResponseEntity<List<TransferRequest>> getAllTransferRequests() {
        List<TransferRequest> requests = transferService.getAllTransferRequests();
        return new ResponseEntity<>(requests, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransferRequest> getTransferRequestById(@PathVariable Long id) {
        try {
            return transferService.getTransferRequestById(id)
                .map(request -> new ResponseEntity<>(request, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<List<TransferRequest>> getTransferRequestsByUser(@PathVariable Long id) {
        List<TransferRequest> requests = transferService.getTransferRequestsByUser(id);
        return new ResponseEntity<>(requests, HttpStatus.OK);
    }

    @PostMapping("/{id}/status")
    public ResponseEntity<String> updateRequestStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateDto dto) {
        try {
            transferService.updateRequestStatus(id, dto);
            return new ResponseEntity<>("Transfer request " + dto.getStatus().toLowerCase() + " successfully", HttpStatus.OK);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Access Denied")) {
                return new ResponseEntity<>(e.getMessage(), HttpStatus.FORBIDDEN);
            }
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}