package com.assettransfer.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "assets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"transferRequests", "transferLogs"})
public class Asset {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "asset_id")
    private Long assetId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "type", nullable = false, length = 50)
    private String type;

    @ManyToOne
    @JoinColumn(name = "current_owner_id")
    private User currentOwner;

    @Column(name = "location", length = 50)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private Status status;

    @Column(name = "added_at")
    private LocalDateTime addedAt;

    @OneToMany(mappedBy = "asset", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TransferRequest> transferRequests;

    @OneToMany(mappedBy = "asset", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TransferLog> transferLogs;

    public enum Status {
        AVAILABLE, IN_TRANSFER, UNDER_REPAIR
    }

    @PrePersist
    protected void onCreate() {
        addedAt = LocalDateTime.now();
        if (status == null) {
            status = Status.AVAILABLE;
        }
    }
}