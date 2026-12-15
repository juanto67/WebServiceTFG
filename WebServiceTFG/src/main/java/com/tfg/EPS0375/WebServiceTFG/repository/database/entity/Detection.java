package com.tfg.EPS0375.WebServiceTFG.repository.database.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "detection")
public class Detection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DetectionStatus status;
    @Column(name = "received_at", nullable = false)
    private LocalDateTime receivedAt;
    @Column(name = "probability")
    private BigDecimal probability;
    @Column(name = "indicators")
    private String[] indicators;
    @Column(name = "reason")
    private String reason;
    @Column(name = "raw_response", columnDefinition = "text")
    private String rawResponse;
    @Column(name = "inference_ms")
    private Integer inferenceMs;
    @Column(name = "has_alert")
    private Boolean hasAlert;
}
