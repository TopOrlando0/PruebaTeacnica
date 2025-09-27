package com.chakray.prueba.repository;

import com.chakray.prueba.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Buscar por email
    Optional<User> findByEmail(String email);

    // Verificar si existe un usuario con ese email (compatible con Oracle)
    @Query("SELECT COUNT(u) > 0 FROM User u WHERE u.email = :email")
    boolean existsByEmail(@Param("email") String email);

    // Buscar por taxId
    Optional<User> findByTaxId(String taxId);

    // Verificar si existe un usuario con ese taxId (compatible con Oracle)
    @Query("SELECT COUNT(u) > 0 FROM User u WHERE u.taxId = :taxId")
    boolean existsByTaxId(@Param("taxId") String taxId);
}
