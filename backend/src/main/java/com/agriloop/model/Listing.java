package com.agriloop.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "listings")
@Getter
@Setter
@NoArgsConstructor
public class Listing {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private User farmer;

    private String wasteType;
    private String title;

    @Column(length = 2000)
    private String description;

    /** quantity still available (reduces when a request is accepted) */
    private double quantityKg;
    private double pricePerKg;

    private String city;
    private String state;
    private Double latitude;
    private Double longitude;

    @Column(length = 1000)
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    private ListingStatus status = ListingStatus.AVAILABLE;

    private LocalDateTime createdAt = LocalDateTime.now();
}
