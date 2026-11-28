package com.agriloop.config;

import com.agriloop.model.Listing;
import com.agriloop.model.Role;
import com.agriloop.model.User;
import com.agriloop.repository.ListingRepository;
import com.agriloop.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final ListingRepository listings;
    private final PasswordEncoder encoder;

    @Value("${app.admin.email}")
    private String adminEmail;
    @Value("${app.admin.password}")
    private String adminPassword;
    @Value("${app.seed-demo:false}")
    private boolean seedDemo;

    public DataSeeder(UserRepository users, ListingRepository listings, PasswordEncoder encoder) {
        this.users = users;
        this.listings = listings;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (!users.existsByEmailIgnoreCase(adminEmail)) {
            User a = new User();
            a.setName("Platform Admin");
            a.setEmail(adminEmail);
            a.setPassword(encoder.encode(adminPassword));
            a.setRole(Role.ADMIN);
            a.setVerified(true);
            users.save(a);
        }
        if (seedDemo && !users.existsByEmailIgnoreCase("farmer@demo.com")) {
            User f = new User();
            f.setName("Ramesh Kumar");
            f.setEmail("farmer@demo.com");
            f.setPassword(encoder.encode("demo123"));
            f.setRole(Role.FARMER);
            f.setPhone("9876500001");
            f.setCity("Karnal");
            f.setState("Haryana");
            f.setLatitude(29.6857);
            f.setLongitude(76.9905);
            f.setLandDetails("8 acres, paddy and wheat");
            f.setVerified(true);
            users.save(f);

            User i = new User();
            i.setName("Anita Sharma");
            i.setEmail("industry@demo.com");
            i.setPassword(encoder.encode("demo123"));
            i.setRole(Role.INDUSTRY);
            i.setCompanyName("GreenFuel Biomass Pvt Ltd");
            i.setGstNumber("06ABCDE1234F1Z5");
            i.setPhone("9876500002");
            i.setCity("Panipat");
            i.setState("Haryana");
            i.setLatitude(29.3909);
            i.setLongitude(76.9635);
            i.setInterestedTypes("RICE_STRAW,WHEAT_STRAW");
            i.setVerified(true);
            users.save(i);

            listings.save(listing(f, "RICE_STRAW", "Basmati rice straw after harvest", 500, 2.5));
            listings.save(listing(f, "WHEAT_STRAW", "Baled wheat straw, dry", 1200, 4.0));
        }
    }

    private Listing listing(User farmer, String type, String title, double qty, double price) {
        Listing l = new Listing();
        l.setFarmer(farmer);
        l.setWasteType(type);
        l.setTitle(title);
        l.setDescription("Stored under shed, ready for pickup.");
        l.setQuantityKg(qty);
        l.setPricePerKg(price);
        l.setCity(farmer.getCity());
        l.setState(farmer.getState());
        l.setLatitude(farmer.getLatitude());
        l.setLongitude(farmer.getLongitude());
        return l;
    }
}
