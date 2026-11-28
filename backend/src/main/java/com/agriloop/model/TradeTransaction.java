package com.agriloop.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
public class TradeTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private PurchaseRequest request;

    @ManyToOne(optional = false)
    private User farmer;

    @ManyToOne(optional = false)
    private User industry;

    private String wasteType;
    private String title;
    private double quantityKg;
    private double pricePerKg;
    private double totalAmount;
    private double co2SavedKg;
    private String paymentMethod;
    private String paymentStatus;
    private LocalDateTime createdAt = LocalDateTime.now();
}
