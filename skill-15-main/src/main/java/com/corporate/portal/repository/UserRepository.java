package com.corporate.portal.repository;

import com.corporate.portal.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA Repository for User entity.
 * Provides CRUD operations and a custom finder by username.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find a user by their unique username.
     * Used during authentication to load user details.
     *
     * @param username the login username
     * @return Optional containing the user if found
     */
    Optional<User> findByUsername(String username);
}
