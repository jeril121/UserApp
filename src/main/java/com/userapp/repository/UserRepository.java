package com.userapp.repository;

import com.userapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Finds a user by their email.
     * @param email The user's email.
     * @return An Optional containing the user if found, or empty if not.
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks if a user with the given email exists.
     * @param email The user's email.
     * @return True if a user with that email exists, false otherwise.
     */
    boolean existsByEmail(String email);
    
    /**
     * Deletes a user by email.
     * @param email The email of the user to delete.
     */
    void deleteByEmail(String email);
}
