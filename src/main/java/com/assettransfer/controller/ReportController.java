package com.assettransfer.controller;

import com.assettransfer.model.TransferLog;
import com.assettransfer.service.AssetService;
import com.assettransfer.service.TransferService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReportController {
    private final AssetService assetService;
    private final TransferService transferService;

    @GetMapping("/transfer-logs/asset/{id}")
    public ResponseEntity<List<TransferLog>> getTransferLogsByAsset(@PathVariable Long id) {
        List<TransferLog> logs = transferService.getTransferLogsByAsset(id);
        return new ResponseEntity<>(logs, HttpStatus.OK);
    }

    @GetMapping("/reports/assets-status")
    public ResponseEntity<List<Map<String, Object>>> getAssetStatusReport() {
        List<Map<String, Object>> report = assetService.getAssetStatusReport();
        return new ResponseEntity<>(report, HttpStatus.OK);
    }
}