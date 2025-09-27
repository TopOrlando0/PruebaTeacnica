package com.chakray.prueba.service;

import com.chakray.prueba.model.User;
import com.chakray.prueba.dto.UserDTO;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public interface UserService {

    User saveUser(User user);

    List<User> getAllUsers();

    Optional<User> getUserById(Long id);

    Optional<User> getUserByEmail(String email);

    Optional<User> getUserByTaxId(String taxId);

    void deleteUser(Long id);

    boolean existsByEmail(String email);

    boolean existsByTaxId(String taxId);

    // --- Métodos para DTO ---
    default UserDTO toDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setTaxId(user.getTaxId());
        dto.setActive(user.getActive());
        return dto;
    }

    default List<UserDTO> toDTOList(List<User> users) {
        return users.stream().map(this::toDTO).collect(Collectors.toList());
    }

    // --- Ordenamiento ---
    default List<User> sortUsers(List<User> users, String sortedBy) {
        if (sortedBy == null || sortedBy.isEmpty()) return users;

        Comparator<User> comparator;
        switch (sortedBy.toLowerCase()) {
            case "id":
                comparator = Comparator.comparing(User::getId, Comparator.nullsLast(Long::compareTo));
                break;
            case "name":
                comparator = Comparator.comparing(User::getFirstName, Comparator.nullsLast(String::compareTo));
                break;
            case "email":
                comparator = Comparator.comparing(User::getEmail, Comparator.nullsLast(String::compareTo));
                break;
            case "phone":
                comparator = Comparator.comparing(User::getPhone, Comparator.nullsLast(String::compareTo));
                break;
            case "tax_id":
                comparator = Comparator.comparing(User::getTaxId, Comparator.nullsLast(String::compareTo));
                break;
            case "created_at":
                comparator = Comparator.comparing(User::getCreatedAt, Comparator.nullsLast(LocalDateTime::compareTo));
                break;
            default:
                return users;
        }
        return users.stream().sorted(comparator).collect(Collectors.toList());
    }

    // --- Filtrado ---
    default List<User> filterUsers(List<User> users, String filter) {
        if (filter == null || filter.isEmpty()) return users;

        String[] parts = filter.split("\\+");
        if (parts.length != 3) return users;

        String attribute = parts[0].toLowerCase();
        String operator = parts[1].toLowerCase();
        String value = parts[2].toLowerCase();

        return users.stream().filter(user -> {
            String fieldValue;
            switch (attribute) {
                case "id":
                    fieldValue = user.getId() != null ? user.getId().toString() : "";
                    break;
                case "name":
                    fieldValue = (user.getFirstName() != null ? user.getFirstName() : "") +
                                 (user.getLastName() != null ? " " + user.getLastName() : "");
                    break;
                case "email":
                    fieldValue = user.getEmail() != null ? user.getEmail() : "";
                    break;
                case "phone":
                    fieldValue = user.getPhone() != null ? user.getPhone() : "";
                    break;
                case "tax_id":
                    fieldValue = user.getTaxId() != null ? user.getTaxId() : "";
                    break;
                case "created_at":
                    fieldValue = user.getCreatedAt() != null ? user.getCreatedAt().toString() : "";
                    break;
                default:
                    return false;
            }
            fieldValue = fieldValue.toLowerCase();
            switch (operator) {
                case "co": return fieldValue.contains(value);
                case "eq": return fieldValue.equals(value);
                case "sw": return fieldValue.startsWith(value);
                case "ew": return fieldValue.endsWith(value);
                default: return false;
            }
        }).collect(Collectors.toList());
    }

    // --- Validaciones ---
    default boolean isValidTaxId(String taxId) {
        String regex = "^[A-ZÑ&]{3,4}\\d{6}[A-Z0-9]{3}$";
        return taxId != null && Pattern.matches(regex, taxId);
    }

    default boolean isValidPhone(String phone) {
        String regex = "^\\+?\\d{10,13}$";
        return phone != null && Pattern.matches(regex, phone);
    }

    // --- Tiempo ---
    default LocalDateTime getCurrentMadagascarTime() {
        return LocalDateTime.now(ZoneId.of("Indian/Antananarivo"));
    }

    // --- AES256 ---
    default SecretKey generateAESKey() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(256);
        return keyGen.generateKey();
    }

    default String encryptPassword(String password, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        byte[] iv = new byte[12]; // Idealmente generar IV aleatorio y guardarlo
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
        byte[] encrypted = cipher.doFinal(password.getBytes());
        return Base64.getEncoder().encodeToString(encrypted);
    }

    default boolean matchPassword(String rawPassword, String encryptedPassword, SecretKey key) throws Exception {
        String encryptedRaw = encryptPassword(rawPassword, key);
        return encryptedRaw.equals(encryptedPassword);
    }
}
