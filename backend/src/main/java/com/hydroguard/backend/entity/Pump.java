package com.hydroguard.backend.entity;

import com.hydroguard.backend.enums.PumpMode;
import com.hydroguard.backend.enums.PumpStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "pumps")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class Pump extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PumpMode mode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PumpStatus status;

    @Builder.Default
    private LocalDateTime lastUpdated = LocalDateTime.now();

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id", nullable = false, unique = true)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Device device;
}