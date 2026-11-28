package com.agriloop.service;

import com.agriloop.common.ApiException;
import com.agriloop.dto.Dtos.*;
import com.agriloop.model.Role;
import com.agriloop.model.User;
import com.agriloop.repository.UserRepository;
import com.agriloop.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AccessService access;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt, AccessService access) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
        this.access = access;
    }

    @Transactional
    public AuthResponse register(RegisterForm f) {
        if (f.role() == Role.ADMIN) {
            throw ApiException.bad("Admin accounts cannot be self-registered");
        }
        if (users.existsByEmailIgnoreCase(f.email())) {
            throw ApiException.bad("An account with this email already exists");
        }
        User u = new User();
        u.setName(f.name().trim());
        u.setEmail(f.email().trim().toLowerCase());
        u.setPassword(encoder.encode(f.password()));
        u.setRole(f.role());
        u.setPhone(f.phone());
        u.setCity(f.city());
        u.setState(f.state());
        u.setLatitude(f.latitude());
        u.setLongitude(f.longitude());
        u.setLandDetails(f.landDetails());
        u.setCompanyName(f.companyName());
        u.setGstNumber(f.gstNumber());
        u.setInterestedTypes(f.interestedTypes());
        users.save(u);
        return new AuthResponse(jwt.generate(u), u);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginForm f) {
        User u = users.findByEmailIgnoreCase(f.email().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if (!encoder.matches(f.password(), u.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        if (u.isBlocked()) {
            throw ApiException.forbidden("Your account is blocked. Contact admin.");
        }
        return new AuthResponse(jwt.generate(u), u);
    }

    @Transactional
    public User updateProfile(Long id, ProfileForm f) {
        User u = access.user(id);
        if (f.name() != null && !f.name().isBlank()) u.setName(f.name().trim());
        if (f.phone() != null) u.setPhone(f.phone());
        if (f.city() != null) u.setCity(f.city());
        if (f.state() != null) u.setState(f.state());
        if (f.latitude() != null) u.setLatitude(f.latitude());
        if (f.longitude() != null) u.setLongitude(f.longitude());
        if (f.landDetails() != null) u.setLandDetails(f.landDetails());
        if (f.companyName() != null) u.setCompanyName(f.companyName());
        if (f.gstNumber() != null) u.setGstNumber(f.gstNumber());
        if (f.interestedTypes() != null) u.setInterestedTypes(f.interestedTypes());
        return u;
    }
}
