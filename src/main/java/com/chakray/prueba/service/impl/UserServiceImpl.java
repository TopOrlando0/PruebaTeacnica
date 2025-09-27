package com.chakray.prueba.service.impl;

import com.chakray.prueba.dto.UserDTO;
import com.chakray.prueba.model.User;
import com.chakray.prueba.repository.UserRepository;
import com.chakray.prueba.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User saveUser(User user) {
        // Si no tiene createdAt, poner fecha actual
        if (user.getCreatedAt() == null) {
            user.setCreatedAt(getCurrentMadagascarTime());
        }
        return userRepository.save(user);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public Optional<User> getUserByTaxId(String taxId) {
        return userRepository.findByTaxId(taxId);
    }

    @Override
    public void deleteUser(Long id) {
        userRepository.findById(id).ifPresent(userRepository::delete);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByTaxId(String taxId) {
        return userRepository.existsByTaxId(taxId);
    }

    // --- Delegados a los métodos del interface para cifrado, validación y utilidades ---
    @Override
    public SecretKey generateAESKey() throws Exception {
        return UserService.super.generateAESKey();
    }

    @Override
    public String encryptPassword(String password, SecretKey key) throws Exception {
        return UserService.super.encryptPassword(password, key);
    }

    @Override
    public boolean matchPassword(String rawPassword, String encryptedPassword, SecretKey key) throws Exception {
        return UserService.super.matchPassword(rawPassword, encryptedPassword, key);
    }

    @Override
    public boolean isValidTaxId(String taxId) {
        return UserService.super.isValidTaxId(taxId);
    }

    @Override
    public boolean isValidPhone(String phone) {
        return UserService.super.isValidPhone(phone);
    }

    @Override
    public LocalDateTime getCurrentMadagascarTime() {
        return UserService.super.getCurrentMadagascarTime();
    }

    @Override
    public List<User> sortUsers(List<User> users, String sortedBy) {
        return UserService.super.sortUsers(users, sortedBy);
    }

    @Override
    public List<User> filterUsers(List<User> users, String filter) {
        return UserService.super.filterUsers(users, filter);
    }

    @Override
    public UserDTO toDTO(User user) {
        return UserService.super.toDTO(user);
    }

    @Override
    public List<UserDTO> toDTOList(List<User> users) {
        return UserService.super.toDTOList(users);
    }
}
