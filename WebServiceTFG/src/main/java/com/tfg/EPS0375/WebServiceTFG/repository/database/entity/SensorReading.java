package com.tfg.EPS0375.WebServiceTFG.repository.database.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sensor_reading")
public class SensorReading {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @Column(name = "measured_at", nullable = false)
    private LocalDateTime measuredAt;

    @Column(name = "temperature_c")
    private BigDecimal temperatureC;

    @Column(name = "humidity_pct")
    private BigDecimal humidityPct;

    @Column(name = "co2_ppm")
    private Integer co2Ppm;

    @Column(name = "pm25")
    private BigDecimal pm25;

    @Column(name = "pm10")
    private BigDecimal pm10;
}
