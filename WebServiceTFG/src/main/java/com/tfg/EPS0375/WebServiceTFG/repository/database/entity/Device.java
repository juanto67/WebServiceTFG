package com.tfg.EPS0375.WebServiceTFG.repository.database.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "device")
public class Device {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @ManyToOne
    @JoinColumn(name = "camera_model_id", nullable = false)
    private CameraModel cameraModel;

    @Column(name = "capture_interval_s", nullable = false)
    private Integer captureIntervalS;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "name_id", nullable = false, unique = true)
    private String nameId;

    @Column(name = "mac_address")
    private String macAddress;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "board")
    private String board;

    @Column(name = "last_seen_at")
    private LocalDateTime lastSeenAt;
}
