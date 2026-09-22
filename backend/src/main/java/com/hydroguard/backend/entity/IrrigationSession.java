package com.hydroguard.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "irrigation_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class IrrigationSession extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ai_plan_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private AiIrrigationPlan aiIrrigationPlan;

    /*
     * Every irrigation session belongs to a farm.
     *
     * This is intentional:
     * irrigation is a farm-level activity, even though
     * the physical command is executed by a device.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farm_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Farm farm;

    /*
     * Device that performed the irrigation.
     *
     * Nullable because a farm can exist without a device,
     * but a real irrigation session will normally have one.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Device device;

    @Column(nullable = false)
    private LocalDateTime startedAt;

    private LocalDateTime endedAt;

    /*
     * Duration of the irrigation session in seconds.
     */
    private Long durationSeconds;

    /*
     * Total water consumed during this irrigation session.
     * Stored in millilitres to match the firmware's
     * water-flow measurement terminology.
     */
    private Double waterUsedMillilitres;

    /*
     * Indicates whether the session completed normally.
     *
     * false can represent an interrupted/safety-stopped session.
     */
    @Builder.Default
    @Column(nullable = false)
    private Boolean completed = false;
}