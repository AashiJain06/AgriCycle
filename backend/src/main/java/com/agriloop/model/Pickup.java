package com.agriloop.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "pickups")
@Getter
@Setter
@NoArgsConstructor
public class Pickup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    private PurchaseRequest request;

    private LocalDate scheduledDate;
    private String timeSlot;
    private String vehicleType;
    private String vehicleNumber;
    private String paymentMethod;

    /** 6 digit handover code - visible only to the farmer */
    private String otp;

    @Enumerated(EnumType.STRING)
    private PickupStatus status = PickupStatus.SCHEDULED;
}
