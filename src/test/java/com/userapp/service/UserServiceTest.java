package com.userapp.service;

import com.userapp.model.User;
import com.userapp.repository.UserRepository;
import com.userapp.request.UserRegistrationRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegisterUser_Success() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setName("John Doe");
        request.setEmail("john.doe@example.com");
        request.setPassword("password123");
        request.setGender("Male");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        User registeredUser = userService.registerUser(request);

        assertNotNull(registeredUser);
        assertEquals("john.doe@example.com", registeredUser.getEmail());
        assertEquals("encodedPassword", registeredUser.getPassword());
        verify(userRepository, times(1)).existsByEmail(request.getEmail());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testRegisterUser_DuplicateEmail_ThrowsException() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setEmail("john.doe@example.com");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> userService.registerUser(request));
        verify(userRepository, times(1)).existsByEmail(request.getEmail());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    void testValidateUser_Success() {
        String email = "john.doe@example.com";
        String password = "password123";
        User user = new User();
        user.setEmail(email);
        user.setPassword("encodedPassword");

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(password, user.getPassword())).thenReturn(true);

        Optional<User> result = userService.validateUser(email, password);

        assertTrue(result.isPresent());
        assertEquals(email, result.get().getEmail());
    }
    
    @Test
    void testValidateUser_InvalidPassword_ReturnsEmptyOptional() {
        String email = "john.doe@example.com";
        String password = "wrongPassword";
        User user = new User();
        user.setEmail(email);
        user.setPassword("encodedPassword");

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(password, user.getPassword())).thenReturn(false);

        Optional<User> result = userService.validateUser(email, password);
        assertFalse(result.isPresent());
    }

    @Test
    @Transactional // Required for deleteByEmail in repository
    void testDeleteUser_Success() {
        String email = "john.doe@example.com";
        when(userRepository.existsByEmail(email)).thenReturn(true);
        doNothing().when(userRepository).deleteByEmail(email);

        boolean result = userService.deleteUser(email);

        assertTrue(result);
        verify(userRepository, times(1)).existsByEmail(email);
        verify(userRepository, times(1)).deleteByEmail(email);
    }
}
