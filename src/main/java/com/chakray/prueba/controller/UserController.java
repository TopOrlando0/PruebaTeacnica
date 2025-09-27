package com.chakray.prueba.controller;

import com.chakray.prueba.dto.UserDTO;
import com.chakray.prueba.model.User;
import com.chakray.prueba.model.Address;
import com.chakray.prueba.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.SecretKey;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Crear usuario con validaciones y contraseña AES256
    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User user) {
        try {
            if (userService.existsByEmail(user.getEmail()))
                return ResponseEntity.badRequest().body("Email already exists");
            if (userService.existsByTaxId(user.getTaxId()))
                return ResponseEntity.badRequest().body("Tax ID already exists");
            if (!userService.isValidTaxId(user.getTaxId()))
                return ResponseEntity.badRequest().body("Invalid tax_id format");
            if (!userService.isValidPhone(user.getPhone()))
                return ResponseEntity.badRequest().body("Invalid phone format");

            SecretKey key = userService.generateAESKey();
            user.setPassword(userService.encryptPassword(user.getPassword(), key));

            // Mantener consistencia bidireccional con direcciones
            Set<Address> addresses = user.getAddresses();
            if (addresses != null) {
                addresses.forEach(addr -> addr.setUser(user));
            }

            User saved = userService.saveUser(user);
            saved.setPassword(null); // no devolver contraseña
            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error creating user: " + e.getMessage());
        }
    }

    // Obtener todos los usuarios con filtrado y ordenamiento opcional
    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers(
            @RequestParam(value = "sortedBy", required = false) String sortedBy,
            @RequestParam(value = "filter", required = false) String filter) {

        List<User> users = userService.getAllUsers();
        if (filter != null && !filter.isEmpty()) users = userService.filterUsers(users, filter);
        if (sortedBy != null && !sortedBy.isEmpty()) users = userService.sortUsers(users, sortedBy);

        return ResponseEntity.ok(userService.toDTOList(users));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(userService::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Actualización completa (PUT)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User updatedUser) {
        return userService.getUserById(id).map(existing -> {
            try {
                if (!existing.getEmail().equals(updatedUser.getEmail()) && userService.existsByEmail(updatedUser.getEmail()))
                    return ResponseEntity.badRequest().body("Email already exists");
                if (!existing.getTaxId().equals(updatedUser.getTaxId()) && userService.existsByTaxId(updatedUser.getTaxId()))
                    return ResponseEntity.badRequest().body("Tax ID already exists");

                existing.setFirstName(updatedUser.getFirstName());
                existing.setLastName(updatedUser.getLastName());
                existing.setEmail(updatedUser.getEmail());
                existing.setPhone(updatedUser.getPhone());
                existing.setTaxId(updatedUser.getTaxId());
                existing.setActive(updatedUser.getActive());

                if (updatedUser.getAddresses() != null)
                    existing.setAddresses(updatedUser.getAddresses());

                User saved = userService.saveUser(existing);
                saved.setPassword(null);
                return ResponseEntity.ok(saved);

            } catch (Exception e) {
                return ResponseEntity.status(500).body("Error updating user: " + e.getMessage());
            }
        }).orElse(ResponseEntity.notFound().build());
    }

    // Actualización parcial (PATCH)
    @PatchMapping("/{id}")
    public ResponseEntity<?> patchUser(@PathVariable Long id, @RequestBody User updatedUser) {
        return userService.getUserById(id).map(existing -> {
            try {
                if (updatedUser.getFirstName() != null) existing.setFirstName(updatedUser.getFirstName());
                if (updatedUser.getLastName() != null) existing.setLastName(updatedUser.getLastName());

                if (updatedUser.getEmail() != null) {
                    if (!existing.getEmail().equals(updatedUser.getEmail()) && userService.existsByEmail(updatedUser.getEmail()))
                        return ResponseEntity.badRequest().body("Email already exists");
                    existing.setEmail(updatedUser.getEmail());
                }

                if (updatedUser.getPhone() != null) {
                    if (!userService.isValidPhone(updatedUser.getPhone()))
                        return ResponseEntity.badRequest().body("Invalid phone format");
                    existing.setPhone(updatedUser.getPhone());
                }

                if (updatedUser.getTaxId() != null) {
                    if (!userService.isValidTaxId(updatedUser.getTaxId()))
                        return ResponseEntity.badRequest().body("Invalid tax_id format");
                    if (!existing.getTaxId().equals(updatedUser.getTaxId()) && userService.existsByTaxId(updatedUser.getTaxId()))
                        return ResponseEntity.badRequest().body("Tax ID already exists");
                    existing.setTaxId(updatedUser.getTaxId());
                }

                if (updatedUser.getPassword() != null) {
                    SecretKey key = userService.generateAESKey();
                    existing.setPassword(userService.encryptPassword(updatedUser.getPassword(), key));
                }

                if (updatedUser.getActive() != null) existing.setActive(updatedUser.getActive());
                if (updatedUser.getAddresses() != null) existing.setAddresses(updatedUser.getAddresses());

                User saved = userService.saveUser(existing);
                saved.setPassword(null);
                return ResponseEntity.ok(saved);

            } catch (Exception e) {
                return ResponseEntity.status(500).body("Error updating user: " + e.getMessage());
            }
        }).orElse(ResponseEntity.notFound().build());
    }

    // Eliminar usuario
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        if (userService.getUserById(id).isEmpty()) return ResponseEntity.notFound().build();
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // Login usando tax_id y contraseña AES256
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam String taxId, @RequestParam String password) {
        return userService.getUserByTaxId(taxId)
                .map(user -> {
                    try {
                        SecretKey key = userService.generateAESKey(); // clave temporal para pruebas
                        String encryptedPassword = userService.encryptPassword(password, key);
                        if (!encryptedPassword.equals(user.getPassword()))
                            return ResponseEntity.status(401).body("Invalid credentials");
                        return ResponseEntity.ok("Login successful");
                    } catch (Exception e) {
                        return ResponseEntity.status(500).body("Error during login: " + e.getMessage());
                    }
                })
                .orElse(ResponseEntity.status(404).body("User not found"));
    }
}
