package com.chakray.prueba.service;

import com.chakray.prueba.model.Address;

import java.util.List;
import java.util.Optional;

public interface AddressService {

    /**
     * Guarda una dirección nueva o actualiza una existente.
     * Básicamente, si ya existe, actualiza sus datos; si no, la crea.
     * @param address La dirección que queremos guardar
     * @return La dirección ya guardada con su ID y relaciones
     */
    Address saveAddress(Address address);

    /**
     * Trae todas las direcciones que hay en la base de datos.
     * Útil para listar todo sin filtros.
     * @return Lista con todas las direcciones
     */
    List<Address> getAllAddresses();

    /**
     * Busca una dirección por su ID.
     * @param id El ID de la dirección que queremos encontrar
     * @return La dirección si la encuentra, o vacío si no existe
     */
    Optional<Address> getAddressById(Long id);

    /**
     * Obtiene todas las direcciones de un usuario específico.
     * Muy útil si quieres ver todas las direcciones que tiene alguien.
     * @param userId El ID del usuario
     * @return Lista de direcciones asociadas a ese usuario
     */
    List<Address> getAddressesByUserId(Long userId);

    /**
     * Borra una dirección de la base de datos usando su ID.
     * Si no existe, no hace nada.
     * @param id ID de la dirección a eliminar
     */
    void deleteAddress(Long id);
}
