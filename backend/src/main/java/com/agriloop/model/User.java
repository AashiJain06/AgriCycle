package com.agriloop.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    private String phone;
    private String city;
    private String state;
    private Double latitude;
    private Double longitude;

    // farmer
    private String landDetails;

    // industry
    private String companyName;
    private String gstNumber;
    /** comma separated waste type keys, e.g. RICE_STRAW,WHEAT_STRAW */
    private String interestedTypes;

    private boolean verified;
    private boolean blocked;
    private LocalDateTime createdAt = LocalDateTime.now();
}
