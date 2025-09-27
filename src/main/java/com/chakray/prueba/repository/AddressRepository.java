package com.chakray.prueba.repository;

import com.chakray.prueba.model.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    // Obtener todas las direcciones de un usuario por su ID
    List<Address> findByUserId(Long userId);
}
