package com.agriloop.dto;

import com.agriloop.model.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class Dtos {
    private Dtos() {
    }

    // ---------- inputs ----------
    public record RegisterForm(
            @NotBlank String name,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6, message = "must be at least 6 characters") String password,
            @NotNull Role role,
            String phone, String city, String state,
            Double latitude, Double longitude,
            String landDetails, String companyName, String gstNumber, String interestedTypes) {
    }

    public record LoginForm(@NotBlank String email, @NotBlank String password) {
    }

    public record ProfileForm(String name, String phone, String city, String state,
                              Double latitude, Double longitude,
                              String landDetails, String companyName, String gstNumber, String interestedTypes) {
    }

    public record ListingForm(
            @NotBlank String wasteType,
            @NotBlank String title,
            String description,
            @NotNull @Positive Double quantityKg,
            @NotNull @Positive Double pricePerKg,
            String city, String state, Double latitude, Double longitude, String imageUrl) {
    }

    public record RequestForm(
            @NotNull Long listingId,
            @NotNull @Positive Double quantityKg,
            @NotNull @Positive Double offeredPricePerKg,
            String message) {
    }

    public record CounterForm(@NotNull @Positive Double pricePerKg) {
    }

    public record PickupForm(
            @NotNull LocalDate scheduledDate,
            @NotBlank String timeSlot,
            @NotBlank String vehicleType,
            String vehicleNumber,
            @NotBlank String paymentMethod) {
    }

    public record OtpForm(@NotBlank String otp) {
    }

    public record ReviewForm(@Min(1) @Max(5) int rating, String reviewText) {
    }

    // ---------- outputs ----------
    public record AuthResponse(String token, User user) {
    }

    public record PriceSuggestion(String wasteType, double minPrice, double suggestedPrice, double maxPrice,
                                  boolean peakSeason, int interestedIndustries, String note) {
    }

    public record ListingView(
            Long id, Long farmerId, String farmerName, boolean farmerVerified, Double farmerRating,
            String wasteType, String wasteLabel, String title, String description,
            double quantityKg, double pricePerKg,
            String city, String state, Double latitude, Double longitude, String imageUrl,
            ListingStatus status, LocalDateTime createdAt,
            Double distanceKm, Double transportCost, double co2Potential) {
    }

    public record PickupView(Long id, LocalDate scheduledDate, String timeSlot, String vehicleType,
                             String vehicleNumber, String paymentMethod, PickupStatus status) {
    }

    public record RequestView(
            Long id, Long listingId, String listingTitle, String wasteType,
            String farmerName, String industryName, String farmerPhone, String industryPhone,
            double quantityKg, double offeredPricePerKg, Double counterPricePerKg, Double agreedPricePerKg,
            String message, RequestStatus status, LocalDateTime createdAt,
            PickupView pickup, String otp, boolean reviewedByMe) {
    }

    public record TxView(Long id, Long requestId, String farmerName, String industryName,
                         String wasteType, String title, double quantityKg, double pricePerKg,
                         double totalAmount, double co2SavedKg, String paymentMethod,
                         String paymentStatus, LocalDateTime createdAt) {
        public static TxView of(TradeTransaction t) {
            return new TxView(t.getId(), t.getRequest().getId(), t.getFarmer().getName(),
                    companyOrName(t.getIndustry()), t.getWasteType(), t.getTitle(), t.getQuantityKg(),
                    t.getPricePerKg(), t.getTotalAmount(), t.getCo2SavedKg(), t.getPaymentMethod(),
                    t.getPaymentStatus(), t.getCreatedAt());
        }
    }

    public static String companyOrName(User u) {
        return (u.getCompanyName() != null && !u.getCompanyName().isBlank()) ? u.getCompanyName() : u.getName();
    }
}
