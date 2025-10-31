package com.assettransfer.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

@Data
public class StatusUpdateDto {
    @NotNull(message = "Approved by user ID is required")
    private Long approvedBy;
    
    @NotBlank(message = "Status is required")
    private String status; // APPROVED or REJECTED
    
    private String remarks;
}