package com.agriloop.service;

import com.agriloop.common.ApiException;
import com.agriloop.model.Role;
import com.agriloop.model.User;
import com.agriloop.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AccessService {
    private final UserRepository users;

    public AccessService(UserRepository users) {
        this.users = users;
    }

    public User user(Long id) {
        return users.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    /** Returns the user only if role matches, not blocked and verified by admin. */
    public User active(Long id, Role role) {
        User u = user(id);
        if (u.getRole() != role) {
            throw ApiException.forbidden("This action is not allowed for your role");
        }
        if (u.isBlocked()) {
            throw ApiException.forbidden("Your account is blocked. Contact admin.");
        }
        if (!u.isVerified()) {
            throw ApiException.forbidden("Your account is not verified yet. Please wait for admin verification.");
        }
        return u;
    }
}
