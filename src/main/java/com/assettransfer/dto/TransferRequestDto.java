package com.assettransfer.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

@Data
public class TransferRequestDto {
    @NotNull(message = "Asset ID is required")
    private Long assetId;
    
    @NotNull(message = "Requested by user ID is required")
    private Long requestedBy;
    
    @NotBlank(message = "To location is required")
    private String toLocation;
    
    private String remarks;
}