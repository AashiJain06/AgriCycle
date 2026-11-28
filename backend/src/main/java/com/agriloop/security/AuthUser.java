package com.agriloop.security;

/** Principal stored in the SecurityContext after the JWT is verified. */
public record AuthUser(Long id, String email, String role) {
}
