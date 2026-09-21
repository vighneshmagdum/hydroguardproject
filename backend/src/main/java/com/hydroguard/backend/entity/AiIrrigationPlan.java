package com.hydroguard.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import com.hydroguard.backend.enums.AiPlanStatus;

@Entity
@Table(name = "ai_irrigation_plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class AiIrrigationPlan extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farm_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Farm farm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Device device;

    @Column(nullable = false)
    private Boolean shouldIrrigate;

    @Column(nullable = false)
    private Integer recommendedDurationMinutes;

    @Column(length = 2000)
    private String reason;

    @Column(nullable = false)
    private Double confidence;

    @Column(length = 1000)
    private String considerations;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AiPlanStatus status;

    private LocalDateTime generatedAt;

    private LocalDateTime approvedAt;

    private LocalDateTime rejectedAt;

    private LocalDateTime executionStartedAt;

    private LocalDateTime executionCompletedAt;

    @Column(length = 1000)
    private String rejectionReason;
}