package com.chakray.prueba.controller;

import com.chakray.prueba.dto.UserDTO;
import com.chakray.prueba.model.User;
import com.chakray.prueba.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private User user1;
    private UserDTO userDTO1;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();

        user1 = new User("Juan", "Pérez", "juan.perez@example.com", "pass1", "5544332211", "JUAP850101ABC");
        user1.setId(1L);

        userDTO1 = new UserDTO();
        userDTO1.setId(user1.getId());
        userDTO1.setFirstName(user1.getFirstName());
        userDTO1.setLastName(user1.getLastName());
        userDTO1.setEmail(user1.getEmail());
        userDTO1.setPhone(user1.getPhone());
        userDTO1.setActive(user1.getActive());
    }

    // ------------------- CREATE -------------------
    @Test
    void testCreateUser_success() throws Exception {
        when(userService.existsByEmail(user1.getEmail())).thenReturn(false);
        when(userService.existsByTaxId(user1.getTaxId())).thenReturn(false);
        when(userService.isValidTaxId(user1.getTaxId())).thenReturn(true);
        when(userService.isValidPhone(user1.getPhone())).thenReturn(true);
        when(userService.generateAESKey()).thenReturn(null); // simplificación
        when(userService.encryptPassword(anyString(), any())).thenReturn("encryptedPass");
        when(userService.saveUser(any(User.class))).thenReturn(user1);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Juan"));

        verify(userService, times(1)).saveUser(any(User.class));
    }

    // ------------------- GET -------------------
    @Test
    void testGetUserById_found() throws Exception {
        when(userService.getUserById(1L)).thenReturn(Optional.of(user1));
        when(userService.toDTO(user1)).thenReturn(userDTO1);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Juan"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void testGetUserById_notFound() throws Exception {
        when(userService.getUserById(2L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/users/2"))
                .andExpect(status().isNotFound());
    }

    // ------------------- DELETE -------------------
    @Test
    void testDeleteUser_success() throws Exception {
        when(userService.getUserById(1L)).thenReturn(Optional.of(user1));

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());

        verify(userService, times(1)).deleteUser(1L);
    }

    @Test
    void testDeleteUser_notFound() throws Exception {
        when(userService.getUserById(2L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/users/2"))
                .andExpect(status().isNotFound());
    }

    // ------------------- PATCH -------------------
    @Test
    void testPatchUser_success() throws Exception {
        User update = new User();
        update.setFirstName("Juanito");

        when(userService.getUserById(1L)).thenReturn(Optional.of(user1));
        when(userService.saveUser(any(User.class))).thenReturn(user1);

        mockMvc.perform(patch("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Juan"));

        verify(userService, times(1)).saveUser(any(User.class));
    }

    // ------------------- LOGIN -------------------
    @Test
    void testLogin_success() throws Exception {
        when(userService.getUserByTaxId(user1.getTaxId())).thenReturn(Optional.of(user1));
        when(userService.generateAESKey()).thenReturn(null);
        when(userService.encryptPassword(anyString(), any())).thenReturn("pass1"); // simulando password correcto

        mockMvc.perform(post("/api/users/login")
                        .param("taxId", user1.getTaxId())
                        .param("password", "pass1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Login successful"));
    }

    @Test
    void testLogin_userNotFound() throws Exception {
        when(userService.getUserByTaxId("XYZ")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/users/login")
                        .param("taxId", "XYZ")
                        .param("password", "123"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testLogin_invalidPassword() throws Exception {
        when(userService.getUserByTaxId(user1.getTaxId())).thenReturn(Optional.of(user1));
        when(userService.generateAESKey()).thenReturn(null);
        when(userService.encryptPassword(anyString(), any())).thenReturn("wrongPass");

        mockMvc.perform(post("/api/users/login")
                        .param("taxId", user1.getTaxId())
                        .param("password", "pass1"))
                .andExpect(status().isUnauthorized());
    }
}
