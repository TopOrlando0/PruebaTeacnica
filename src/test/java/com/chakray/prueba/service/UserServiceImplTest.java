package com.chakray.prueba.service;

import com.chakray.prueba.model.User;
import com.chakray.prueba.repository.UserRepository;
import com.chakray.prueba.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        user1 = new User("Juan", "Pérez", "juan.perez@example.com", "pass1", "5544332211", "JUAP850101ABC");
        user1.setId(1L);
        user2 = new User("María", "González", "maria.gonzalez@example.com", "pass2", "5511223344", "MARG900202XYZ");
        user2.setId(2L);
    }

    @Test
    void testSaveUser() {
        when(userRepository.save(user1)).thenReturn(user1);
        User saved = userService.saveUser(user1);
        assertNotNull(saved);
        assertEquals("Juan", saved.getFirstName());
        verify(userRepository, times(1)).save(user1);
    }

    @Test
    void testGetAllUsers() {
        when(userRepository.findAll()).thenReturn(Arrays.asList(user1, user2));
        List<User> users = userService.getAllUsers();
        assertEquals(2, users.size());
        verify(userRepository, times(1)).findAll();
    }

    @Test
    void testGetUserById() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user1));
        Optional<User> found = userService.getUserById(1L);
        assertTrue(found.isPresent());
        assertEquals("Juan", found.get().getFirstName());
    }

    @Test
    void testExistsByEmail() {
        when(userRepository.existsByEmail("juan.perez@example.com")).thenReturn(true);
        assertTrue(userService.existsByEmail("juan.perez@example.com"));
    }
}
