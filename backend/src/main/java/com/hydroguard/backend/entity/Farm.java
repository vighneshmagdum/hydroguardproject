package com.hydroguard.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "farms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class Farm extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Farm name is required")
    @Column(nullable = false)
    private String name;

    @Column(length = 255)
    private String location;

    @Column(length = 100)
    private String cropType;

    @Column(length = 100)
    private String soilType;

    private Double area;

    /*
     * The customer owns the farm.
     *
     * A customer can have multiple farms.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Customer customer;

    /*
     * A farm can currently have zero or one HydroGuard device.
     *
     * The Device entity owns the actual database relationship
     * through its farm_id foreign key.
     */
    @OneToOne(
            mappedBy = "farm",
            fetch = FetchType.LAZY
    )
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Device device;
}