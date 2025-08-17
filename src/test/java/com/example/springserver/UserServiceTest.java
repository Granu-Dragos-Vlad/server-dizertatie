package com.example.springserver;

import com.example.springserver.exception.EmailAlreadyExistsException;
import com.example.springserver.exception.UserAlreadyExistsException;
import com.example.springserver.exception.UserNotFoundException;
import com.example.springserver.repository.UserRepository;
import com.example.springserver.repository.entity.User;
import com.example.springserver.service.implementation.UserServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("testuser", "test@example.com", "password123");
    }

    @Test
    void addUser_success() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());

        userService.addUser("testuser", "test@example.com", "password123");

        verify(userRepository).save(any(User.class));
    }

    @Test
    void addUser_usernameExists_throwsException() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        assertThrows(UserAlreadyExistsException.class, () ->
                userService.addUser("testuser", "new@example.com", "pass"));
    }

    @Test
    void addUser_emailExists_throwsException() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        assertThrows(EmailAlreadyExistsException.class, () ->
                userService.addUser("testuser", "test@example.com", "pass"));
    }

    @Test
    void deleteUser_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        boolean result = userService.deleteUser(1L);

        assertTrue(result);
        verify(userRepository).delete(testUser);
    }

    @Test
    void deleteUser_userNotFound_throwsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.deleteUser(1L));
    }

    @Test
    void getAllUsers_returnsList() {
        List<User> users = List.of(testUser);
        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertEquals(1, result.size());
        assertEquals("testuser", result.get(0).getUsername());
    }

    @Test
    void getUserById_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        User result = userService.getUserById(1L);

        assertEquals("testuser", result.getUsername());
    }

    @Test
    void getUserById_userNotFound_throwsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserById(1L));
    }

    @Test
    void authenticate_success() {
        User userWithHashedPassword = new User("testuser", "test@example.com", userService.hashPassword("password123"));
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(userWithHashedPassword));

        boolean result = userService.authenticate("test@example.com", "password123");

        assertTrue(result);
    }

    @Test
    void authenticate_invalidPassword_returnsFalse() {
        User userWithHashedPassword = new User("testuser", "test@example.com", userService.hashPassword("wrongpass"));
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(userWithHashedPassword));

        boolean result = userService.authenticate("test@example.com", "password123");

        assertFalse(result);
    }

    @Test
    void authenticate_userNotFound_returnsFalse() {
        when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        boolean result = userService.authenticate("notfound@example.com", "password123");

        assertFalse(result);
    }

    @Test
    void resetPassword_success() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        boolean result = userService.resetPassword("test@example.com", "newpassword");

        assertTrue(result);
        verify(userRepository).save(testUser);
    }

    @Test
    void resetPassword_userNotFound_throwsException() {
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                userService.resetPassword("unknown@example.com", "pass"));
    }
}
