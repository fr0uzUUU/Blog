package com.blog.blog.service;

import com.blog.blog.model.User;
import com.blog.blog.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder encoder;
    private UserService userService;

    @BeforeEach
    void setup() {
        userRepository = mock(UserRepository.class);
        encoder = mock(PasswordEncoder.class);
        userService = new UserService(userRepository, encoder);
    }

    @Test
    void register_shouldHashPassword_andSaveUser() {
        when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.empty());
        when(encoder.encode("pass")).thenReturn("HASH");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User saved = userService.register("jan", "a@b.com", "pass");

        assertEquals("jan", saved.getUsername());
        assertEquals("a@b.com", saved.getEmail());
        assertEquals("HASH", saved.getPassword());

        verify(encoder).encode("pass");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("HASH", captor.getValue().getPassword());
    }

    @Test
    void register_shouldFail_whenEmailAlreadyExists() {
        when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.of(new User()));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.register("jan", "a@b.com", "pass")
        );

        assertEquals("Email already in use", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void authenticate_shouldFail_onWrongPassword() {
        User u = new User();
        u.setEmail("a@b.com");
        u.setPassword("HASH");

        when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.of(u));
        when(encoder.matches("bad", "HASH")).thenReturn(false);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.authenticate("a@b.com", "bad")
        );

        assertEquals("Invalid credentials", ex.getMessage());
    }
}
