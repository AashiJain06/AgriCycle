package com.agriloop.service;

import com.agriloop.common.ApiException;
import com.agriloop.dto.Dtos.*;
import com.agriloop.model.*;
import com.agriloop.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.List;

@Service
public class RequestService {
    private static final SecureRandom RNG = new SecureRandom();

    private final RequestRepository requests;
    private final ListingRepository listings;
    private final PickupRepository pickups;
    private final TradeTransactionRepository txs;
    private final ReviewRepository reviews;
    private final AccessService access;
    private final InsightService insights;
    private final NotificationService notifications;

    public RequestService(RequestRepository requests, ListingRepository listings, PickupRepository pickups,
                          TradeTransactionRepository txs, ReviewRepository reviews, AccessService access,
                          InsightService insights, NotificationService notifications) {
        this.requests = requests;
        this.listings = listings;
        this.pickups = pickups;
        this.txs = txs;
        this.reviews = reviews;
        this.access = access;
        this.insights = insights;
        this.notifications = notifications;
    }

    // ---------------- industry: create ----------------
    @Transactional
    public RequestView create(Long industryId, RequestForm f) {
        User ind = access.active(industryId, Role.INDUSTRY);
        Listing l = listings.findById(f.listingId()).orElseThrow(() -> ApiException.notFound("Listing not found"));
        if (l.getStatus() != ListingStatus.AVAILABLE) {
            throw ApiException.bad("This listing is no longer available");
        }
        if (f.quantityKg() > l.getQuantityKg()) {
            throw ApiException.bad("Requested quantity is more than the available " + l.getQuantityKg() + " kg");
        }
        if (requests.existsByListingIdAndIndustryIdAndStatusIn(l.getId(), industryId,
                List.of(RequestStatus.PENDING, RequestStatus.COUNTERED, RequestStatus.ACCEPTED))) {
            throw ApiException.bad("You already have an open request for this listing");
        }
        PurchaseRequest r = new PurchaseRequest();
        r.setListing(l);
        r.setIndustry(ind);
        r.setQuantityKg(f.quantityKg());
        r.setOfferedPricePerKg(f.offeredPricePerKg());
        r.setMessage(f.message());
        requests.save(r);
        notifications.send(l.getFarmer(), "New purchase request from " + displayName(ind) + " for "
                + f.quantityKg() + " kg of " + l.getTitle() + " at Rs " + f.offeredPricePerKg() + "/kg");
        return view(r, ind);
    }

    // ---------------- lists ----------------
    @Transactional(readOnly = true)
    public List<RequestView> incoming(Long farmerId) {
        User u = access.user(farmerId);
        return requests.findByListingFarmerIdOrderByCreatedAtDesc(farmerId).stream().map(r -> view(r, u)).toList();
    }

    @Transactional(readOnly = true)
    public List<RequestView> outgoing(Long industryId) {
        User u = access.user(industryId);
        return requests.findByIndustryIdOrderByCreatedAtDesc(industryId).stream().map(r -> view(r, u)).toList();
    }

    @Transactional(readOnly = true)
    public List<RequestView> all(Long adminId) {
        User u = access.user(adminId);
        return requests.findAllByOrderByCreatedAtDesc().stream().map(r -> view(r, u)).toList();
    }

    // ---------------- farmer actions ----------------
    @Transactional
    public RequestView farmerAccept(Long farmerId, Long id) {
        User farmer = access.active(farmerId, Role.FARMER);
        PurchaseRequest r = loadForFarmer(farmerId, id);
        if (r.getStatus() != RequestStatus.PENDING) {
            throw ApiException.bad("Only pending requests can be accepted");
        }
        reserve(r, r.getOfferedPricePerKg());
        notifications.send(r.getIndustry(), "Your request for " + r.getListing().getTitle()
                + " was accepted. Please schedule the pickup.");
        return view(r, farmer);
    }

    @Transactional
    public RequestView farmerReject(Long farmerId, Long id) {
        User farmer = access.active(farmerId, Role.FARMER);
        PurchaseRequest r = loadForFarmer(farmerId, id);
        if (r.getStatus() != RequestStatus.PENDING && r.getStatus() != RequestStatus.COUNTERED) {
            throw ApiException.bad("This request can no longer be rejected");
        }
        r.setStatus(RequestStatus.REJECTED);
        notifications.send(r.getIndustry(), "Your request for " + r.getListing().getTitle() + " was rejected.");
        return view(r, farmer);
    }

    @Transactional
    public RequestView farmerCounter(Long farmerId, Long id, double price) {
        User farmer = access.active(farmerId, Role.FARMER);
        PurchaseRequest r = loadForFarmer(farmerId, id);
        if (r.getStatus() != RequestStatus.PENDING) {
            throw ApiException.bad("You can counter only a pending request");
        }
        r.setCounterPricePerKg(price);
        r.setStatus(RequestStatus.COUNTERED);
        notifications.send(r.getIndustry(), "Farmer countered with Rs " + price + "/kg for "
                + r.getListing().getTitle() + ". Accept or cancel.");
        return view(r, farmer);
    }

    // ---------------- industry actions ----------------
    @Transactional
    public RequestView industryAcceptCounter(Long industryId, Long id) {
        User ind = access.active(industryId, Role.INDUSTRY);
        PurchaseRequest r = loadForIndustry(industryId, id);
        if (r.getStatus() != RequestStatus.COUNTERED || r.getCounterPricePerKg() == null) {
            throw ApiException.bad("There is no counter offer to accept");
        }
        reserve(r, r.getCounterPricePerKg());
        notifications.send(r.getListing().getFarmer(), displayName(ind) + " accepted your counter offer for "
                + r.getListing().getTitle() + ".");
        return view(r, ind);
    }

    @Transactional
    public RequestView industryCancel(Long industryId, Long id) {
        User ind = access.user(industryId);
        PurchaseRequest r = loadForIndustry(industryId, id);
        if (r.getStatus() != RequestStatus.PENDING && r.getStatus() != RequestStatus.COUNTERED) {
            throw ApiException.bad("Only pending or countered requests can be cancelled");
        }
        r.setStatus(RequestStatus.CANCELLED);
        return view(r, ind);
    }

    @Transactional
    public RequestView schedulePickup(Long industryId, Long id, PickupForm f) {
        User ind = access.active(industryId, Role.INDUSTRY);
        PurchaseRequest r = loadForIndustry(industryId, id);
        if (r.getStatus() != RequestStatus.ACCEPTED) {
            throw ApiException.bad("Pickup can be scheduled only for accepted requests");
        }
        if (pickups.findByRequestId(id).isPresent()) {
            throw ApiException.bad("Pickup is already scheduled");
        }
        if (f.scheduledDate().isBefore(LocalDate.now())) {
            throw ApiException.bad("Pickup date cannot be in the past");
        }
        Pickup p = new Pickup();
        p.setRequest(r);
        p.setScheduledDate(f.scheduledDate());
        p.setTimeSlot(f.timeSlot());
        p.setVehicleType(f.vehicleType());
        p.setVehicleNumber(f.vehicleNumber());
        p.setPaymentMethod(f.paymentMethod());
        p.setOtp(String.format("%06d", RNG.nextInt(1_000_000)));
        pickups.save(p);
        notifications.send(r.getListing().getFarmer(), "Pickup scheduled on " + f.scheduledDate() + " ("
                + f.timeSlot() + ") for " + r.getListing().getTitle()
                + ". Share your handover OTP only when the material is loaded.");
        return view(r, ind);
    }

    @Transactional
    public RequestView confirmPickup(Long industryId, Long id, String otp) {
        User ind = access.active(industryId, Role.INDUSTRY);
        PurchaseRequest r = loadForIndustry(industryId, id);
        Pickup p = pickups.findByRequestId(id).orElseThrow(() -> ApiException.bad("No pickup is scheduled yet"));
        if (p.getStatus() != PickupStatus.SCHEDULED || r.getStatus() != RequestStatus.ACCEPTED) {
            throw ApiException.bad("This pickup is already completed");
        }
        if (!p.getOtp().equals(otp.trim())) {
            throw ApiException.bad("Incorrect OTP. Ask the farmer for the 6 digit handover code.");
        }
        p.setStatus(PickupStatus.COMPLETED);
        r.setStatus(RequestStatus.COMPLETED);

        double price = r.getAgreedPricePerKg();
        TradeTransaction t = new TradeTransaction();
        t.setRequest(r);
        t.setFarmer(r.getListing().getFarmer());
        t.setIndustry(r.getIndustry());
        t.setWasteType(r.getListing().getWasteType());
        t.setTitle(r.getListing().getTitle());
        t.setQuantityKg(r.getQuantityKg());
        t.setPricePerKg(price);
        t.setTotalAmount(InsightService.round2(price * r.getQuantityKg()));
        t.setCo2SavedKg(insights.co2Saved(r.getListing().getWasteType(), r.getQuantityKg()));
        t.setPaymentMethod(p.getPaymentMethod());
        t.setPaymentStatus("PAID");
        txs.save(t);

        notifications.send(r.getListing().getFarmer(), "Handover confirmed. Rs " + t.getTotalAmount()
                + " recorded for " + r.getQuantityKg() + " kg. You avoided about " + t.getCo2SavedKg() + " kg CO2e!");
        return view(r, ind);
    }

    // ---------------- reviews ----------------
    @Transactional
    public void review(Long userId, Long id, ReviewForm f) {
        User u = access.user(userId);
        PurchaseRequest r = load(id);
        if (r.getStatus() != RequestStatus.COMPLETED) {
            throw ApiException.bad("You can review only completed deals");
        }
        User farmer = r.getListing().getFarmer();
        User ind = r.getIndustry();
        User reviewee;
        if (u.getId().equals(farmer.getId())) {
            reviewee = ind;
        } else if (u.getId().equals(ind.getId())) {
            reviewee = farmer;
        } else {
            throw ApiException.forbidden("You are not part of this deal");
        }
        if (reviews.existsByRequestIdAndReviewerId(id, userId)) {
            throw ApiException.bad("You have already reviewed this deal");
        }
        Review rv = new Review();
        rv.setRequest(r);
        rv.setReviewer(u);
        rv.setReviewee(reviewee);
        rv.setRating(f.rating());
        rv.setReviewText(f.reviewText());
        reviews.save(rv);
    }

    // ---------------- helpers ----------------
    private void reserve(PurchaseRequest r, double price) {
        Listing l = r.getListing();
        if (l.getStatus() != ListingStatus.AVAILABLE || r.getQuantityKg() > l.getQuantityKg() + 1e-9) {
            throw ApiException.bad("Not enough quantity is left in this listing");
        }
        l.setQuantityKg(InsightService.round2(l.getQuantityKg() - r.getQuantityKg()));
        if (l.getQuantityKg() <= 0.0001) {
            l.setQuantityKg(0);
            l.setStatus(ListingStatus.SOLD);
        }
        r.setAgreedPricePerKg(price);
        r.setStatus(RequestStatus.ACCEPTED);
    }

    private PurchaseRequest load(Long id) {
        return requests.findById(id).orElseThrow(() -> ApiException.notFound("Request not found"));
    }

    private PurchaseRequest loadForFarmer(Long farmerId, Long id) {
        PurchaseRequest r = load(id);
        if (!r.getListing().getFarmer().getId().equals(farmerId)) {
            throw ApiException.forbidden("This request is not for your listing");
        }
        return r;
    }

    private PurchaseRequest loadForIndustry(Long industryId, Long id) {
        PurchaseRequest r = load(id);
        if (!r.getIndustry().getId().equals(industryId)) {
            throw ApiException.forbidden("This is not your request");
        }
        return r;
    }

    private static String displayName(User u) {
        return com.agriloop.dto.Dtos.companyOrName(u);
    }

    public RequestView view(PurchaseRequest r, User viewer) {
        Listing l = r.getListing();
        User farmer = l.getFarmer();
        User ind = r.getIndustry();
        boolean reveal = viewer.getRole() == Role.ADMIN
                || r.getStatus() == RequestStatus.ACCEPTED || r.getStatus() == RequestStatus.COMPLETED;
        Pickup p = pickups.findByRequestId(r.getId()).orElse(null);
        PickupView pv = p == null ? null : new PickupView(p.getId(), p.getScheduledDate(), p.getTimeSlot(),
                p.getVehicleType(), p.getVehicleNumber(), p.getPaymentMethod(), p.getStatus());
        String otp = (p != null && p.getStatus() == PickupStatus.SCHEDULED && viewer.getId().equals(farmer.getId()))
                ? p.getOtp() : null;
        boolean reviewed = reviews.existsByRequestIdAndReviewerId(r.getId(), viewer.getId());
        return new RequestView(r.getId(), l.getId(), l.getTitle(), l.getWasteType(),
                farmer.getName(), displayName(ind),
                reveal ? farmer.getPhone() : null, reveal ? ind.getPhone() : null,
                r.getQuantityKg(), r.getOfferedPricePerKg(), r.getCounterPricePerKg(), r.getAgreedPricePerKg(),
                r.getMessage(), r.getStatus(), r.getCreatedAt(), pv, otp, reviewed);
    }
}
