package com.agriloop.repository;

import com.agriloop.model.Role;
import com.agriloop.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<User> findByRoleAndVerifiedTrue(Role role);
    List<User> findAllByOrderByCreatedAtDesc();
    long countByRole(Role role);
    long countByRoleAndVerifiedFalse(Role role);
}
