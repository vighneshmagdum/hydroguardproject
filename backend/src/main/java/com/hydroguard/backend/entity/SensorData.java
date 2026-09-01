package com.hydroguard.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "sensor_data")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class SensorData extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * Soil moisture reported directly by the HydroGuard device.
     */
    private Double soilMoisturePercentage;

    /*
     * Pump operating state reported by the device.
     */
    private Boolean pumpState;

    /*
     * Solenoid valve operating state reported by the device.
     */
    private Boolean solenoidValveState;

    /*
     * Indicates whether water flow is currently detected.
     */
    private Boolean waterFlowInProgress;

    /*
     * Device Wi-Fi signal strength.
     */
    private Integer wifiSignalStrength;

    /*
     * ESP8266 memory usage.
     */
    private Double memoryUsage;

    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    /*
     * Every telemetry record belongs to one physical device.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Device device;
}