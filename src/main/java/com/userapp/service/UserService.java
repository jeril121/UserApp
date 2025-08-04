package com.userapp.service;

import com.userapp.model.Role;
import com.userapp.model.User;
import com.userapp.repository.UserRepository;
import com.userapp.request.UserRegistrationRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RestTemplate restTemplate;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.restTemplate = new RestTemplate();
    }

    /**
     * Registers a new user.
     * @param request The user registration request DTO.
     * @return The registered user entity.
     * @throws IllegalStateException if a user with the same email already exists.
     */
    @Transactional
    public User registerUser(UserRegistrationRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalStateException("Email already registered!");
        }
        
        // Fetch public IP and country from external APIs
        Map<String, String> ipDetails = getPublicIpAndCountry();

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setGender(request.getGender());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setIpAddress(ipDetails.get("ip"));
        user.setCountry(ipDetails.get("country"));
        user.setRole(Role.USER); // Default role is USER

        return userRepository.save(user);
    }
    
    /**
     * Retrieves all users. This method is intended for admin users only.
     * @return A list of all users.
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    /**
     * Deletes a user by email. This method is intended for admin users only.
     * @param email The email of the user to delete.
     * @return True if the user was deleted, false otherwise.
     */
    @Transactional
    public boolean deleteUser(String email) {
        if (!userRepository.existsByEmail(email)) {
            return false;
        }
        userRepository.deleteByEmail(email);
        return true;
    }
    
    /**
     * Validates a user's credentials.
     * @param email The user's email.
     * @param password The user's plain text password.
     * @return An Optional containing the user if credentials are valid, or empty otherwise.
     */
    public Optional<User> validateUser(String email, String password) {
        return userRepository.findByEmail(email)
                .filter(user -> passwordEncoder.matches(password, user.getPassword()));
    }

    /**
     * Fetches the public IP address from ipify.org and its corresponding country from ip-api.com.
     * @return A Map containing the IP address and country.
     */
    private Map<String, String> getPublicIpAndCountry() {
        Map<String, String> ipDetails = new HashMap<>();
        ipDetails.put("ip", "Unknown");
        ipDetails.put("country", "Unknown");
        
        try {
            // Get public IP from ipify.org
            ResponseEntity<Map> ipResponse = restTemplate.getForEntity("https://api.ipify.org?format=json", Map.class);
            String publicIp = (String) ipResponse.getBody().get("ip");
            ipDetails.put("ip", publicIp);

            // Get country from ip-api.com
            String countryApiUrl = "http://ip-api.com/json/" + publicIp;
            ResponseEntity<Map> countryResponse = restTemplate.getForEntity(countryApiUrl, Map.class);
            String country = (String) countryResponse.getBody().get("country");
            ipDetails.put("country", country);
        } catch (Exception e) {
            System.err.println("Failed to fetch IP or country details from external APIs.");
            e.printStackTrace();
        }

        return ipDetails;
    }

    /**
     * Helper method to find a user by email for security authentication.
     */
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }
}
