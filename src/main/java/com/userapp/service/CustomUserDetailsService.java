package com.userapp.service;

import com.userapp.model.User;
import com.userapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Custom implementation of UserDetailsService to load user-specific data during authentication.
 * This service fetches user details from the database.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Autowired
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Locates the user based on the username. In our case, the username is the email.
     * @param username The email of the user attempting to authenticate.
     * @return A UserDetails object for the authenticated user.
     * @throws UsernameNotFoundException if the user could not be found or the user has no authority.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Find the user by their email
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));
        
        // Build a UserDetails object from the User entity.
        // We use the User.builder from Spring Security to create a secure UserDetails object.
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword()) // The stored, encoded password.
                .roles(user.getRole().name()) // The role (e.g., ADMIN, USER).
                .build();
    }
}
