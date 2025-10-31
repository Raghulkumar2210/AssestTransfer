package com.assettransfer.controller;

import com.assettransfer.model.*;
import com.assettransfer.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class WebController {
    private final UserService userService;
    private final AssetService assetService;
    private final TransferService transferService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<User> users = userService.getAllUsers();
        List<Asset> assets = assetService.getAllAssets();
        List<TransferRequest> requests = transferService.getAllTransferRequests();
        
        // Count assets by status
        long availableCount = assets.stream().filter(a -> a.getStatus() == Asset.Status.AVAILABLE).count();
        long inTransferCount = assets.stream().filter(a -> a.getStatus() == Asset.Status.IN_TRANSFER).count();
        long underRepairCount = assets.stream().filter(a -> a.getStatus() == Asset.Status.UNDER_REPAIR).count();
        
        // Count requests by status
        long pendingCount = requests.stream().filter(r -> r.getRequestStatus() == TransferRequest.RequestStatus.PENDING).count();
        long approvedCount = requests.stream().filter(r -> r.getRequestStatus() == TransferRequest.RequestStatus.APPROVED).count();
        long rejectedCount = requests.stream().filter(r -> r.getRequestStatus() == TransferRequest.RequestStatus.REJECTED).count();
        
        model.addAttribute("users", users);
        model.addAttribute("assets", assets);
        model.addAttribute("requests", requests);
        model.addAttribute("statusReport", assetService.getAssetStatusReport());
        
        // Chart data
        model.addAttribute("availableCount", availableCount);
        model.addAttribute("inTransferCount", inTransferCount);
        model.addAttribute("underRepairCount", underRepairCount);
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("approvedCount", approvedCount);
        model.addAttribute("rejectedCount", rejectedCount);
        
        return "dashboard";
    }

    @GetMapping("/users")
    public String users(Model model, @RequestParam(required = false) String search, 
                       @RequestParam(required = false) String role) {
        List<User> users;
        if (search != null && !search.trim().isEmpty()) {
            users = userService.searchUsers(search);
        } else if (role != null && !role.trim().isEmpty()) {
            users = userService.getUsersByRole(User.Role.valueOf(role.toUpperCase()));
        } else {
            users = userService.getAllUsers();
        }
        model.addAttribute("users", users);
        model.addAttribute("user", new User());
        model.addAttribute("search", search);
        model.addAttribute("selectedRole", role);
        return "users";
    }

    @PostMapping("/users")
    public String createUser(@ModelAttribute User user, RedirectAttributes redirectAttributes) {
        try {
            if (user.getName() == null || user.getEmail() == null) {
                redirectAttributes.addFlashAttribute("error", "Name and email are required");
                return "redirect:/users";
            }
            userService.createUser(user);
            redirectAttributes.addFlashAttribute("success", "User created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/users";
    }

    @GetMapping("/assets")
    public String assets(Model model, @RequestParam(required = false) String search, 
                        @RequestParam(required = false) String status) {
        List<Asset> assets;
        if (search != null && !search.trim().isEmpty()) {
            assets = assetService.searchAssets(search);
        } else if (status != null && !status.trim().isEmpty()) {
            assets = assetService.getAssetsByStatus(Asset.Status.valueOf(status.toUpperCase()));
        } else {
            assets = assetService.getAllAssets();
        }
        model.addAttribute("assets", assets);
        model.addAttribute("asset", new Asset());
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("search", search);
        model.addAttribute("selectedStatus", status);
        return "assets";
    }

    @PostMapping("/assets")
    public String createAsset(@ModelAttribute Asset asset, RedirectAttributes redirectAttributes) {
        try {
            if (asset.getName() == null || asset.getType() == null) {
                redirectAttributes.addFlashAttribute("error", "Asset name and type are required");
                return "redirect:/assets";
            }
            assetService.createAsset(asset);
            redirectAttributes.addFlashAttribute("success", "Asset created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/assets";
    }

    @GetMapping("/transfers")
    public String transfers(Model model, @RequestParam(required = false) String status) {
        List<TransferRequest> requests;
        if (status != null && !status.trim().isEmpty()) {
            requests = transferService.getTransferRequestsByStatus(TransferRequest.RequestStatus.valueOf(status.toUpperCase()));
        } else {
            requests = transferService.getAllTransferRequests();
        }
        
        // Get current user role for UI permissions
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = auth.getName();
        User currentUser = userService.getUserByEmail(currentUserEmail).orElse(null);
        
        model.addAttribute("requests", requests);
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("assets", assetService.getAssetsByStatus(Asset.Status.AVAILABLE));
        model.addAttribute("selectedStatus", status);
        model.addAttribute("currentUser", currentUser);
        return "transfers";
    }

    @PostMapping("/transfers")
    public String createTransfer(@RequestParam Long assetId, @RequestParam String toLocation, 
                               @RequestParam(required = false) String remarks, RedirectAttributes redirectAttributes) {
        try {
            // Get current logged-in user
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String currentUserEmail = auth.getName();
            User currentUser = userService.getUserByEmail(currentUserEmail).orElse(null);
            
            if (currentUser == null) {
                redirectAttributes.addFlashAttribute("error", "User not found. Please login again.");
                return "redirect:/transfers";
            }
            
            com.assettransfer.dto.TransferRequestDto dto = new com.assettransfer.dto.TransferRequestDto();
            dto.setAssetId(assetId);
            dto.setRequestedBy(currentUser.getUserId()); // Use current user's ID
            dto.setToLocation(toLocation);
            dto.setRemarks(remarks);
            transferService.createTransferRequest(dto);
            redirectAttributes.addFlashAttribute("success", "Transfer request created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/transfers";
    }

    @PostMapping("/transfers/{id}/approve")
    public String approveTransfer(@PathVariable Long id, @RequestParam(required = false) String remarks, 
                                RedirectAttributes redirectAttributes) {
        try {
            // Get current logged-in user
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String currentUserEmail = auth.getName();
            User currentUser = userService.getUserByEmail(currentUserEmail).orElse(null);
            
            if (currentUser == null) {
                redirectAttributes.addFlashAttribute("error", "User not found. Please login again.");
                return "redirect:/transfers";
            }
            
            com.assettransfer.dto.StatusUpdateDto dto = new com.assettransfer.dto.StatusUpdateDto();
            dto.setApprovedBy(currentUser.getUserId()); // Use current user's ID
            dto.setStatus("APPROVED");
            dto.setRemarks(remarks);
            transferService.updateRequestStatus(id, dto);
            redirectAttributes.addFlashAttribute("success", "Transfer request approved!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/transfers";
    }

    @PostMapping("/transfers/{id}/reject")
    public String rejectTransfer(@PathVariable Long id, @RequestParam(required = false) String remarks, 
                               RedirectAttributes redirectAttributes) {
        try {
            // Get current logged-in user
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String currentUserEmail = auth.getName();
            User currentUser = userService.getUserByEmail(currentUserEmail).orElse(null);
            
            if (currentUser == null) {
                redirectAttributes.addFlashAttribute("error", "User not found. Please login again.");
                return "redirect:/transfers";
            }
            
            com.assettransfer.dto.StatusUpdateDto dto = new com.assettransfer.dto.StatusUpdateDto();
            dto.setApprovedBy(currentUser.getUserId()); // Use current user's ID
            dto.setStatus("REJECTED");
            dto.setRemarks(remarks);
            transferService.updateRequestStatus(id, dto);
            redirectAttributes.addFlashAttribute("success", "Transfer request rejected!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/transfers";
    }
}