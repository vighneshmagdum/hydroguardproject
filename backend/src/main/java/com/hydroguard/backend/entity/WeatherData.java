package com.hydroguard.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "weather_data")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class WeatherData extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * Weather belongs to a Farm, not directly to a Device.
     *
     * This allows HydroGuard to provide weather-based
     * farm insights even when no device is installed.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farm_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Farm farm;

    private Double latitude;

    private Double longitude;

    private Double temperature;

    private Double humidity;

    private Double precipitationProbability;

    private Double rainfall;

    private Double windSpeed;

    private Double evapotranspiration;

    @Column(nullable = false)
    private LocalDateTime observedAt;
}