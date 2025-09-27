package com.chakray.prueba.mapper;

import com.chakray.prueba.dto.AddressDTO;
import com.chakray.prueba.model.Address;
import com.chakray.prueba.model.User;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Clase utilitaria para convertir entre Address (entidad) y AddressDTO.
 * Esto lo uso para no mezclar la lógica de transformación dentro de los controladores o servicios.
 */
public class AddressMapper {

    // Convierte de Address a AddressDTO
    public static AddressDTO toDTO(Address address) {
        if (address == null) return null;

        return new AddressDTO(
                address.getId(),
                address.getName(),
                address.getStreet(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry(),
                address.getCountryCode(),
                address.getUser() != null ? address.getUser().getId() : null
        );
    }

    // Convierte de AddressDTO a Address (necesito un User si voy a asociar la dirección a alguien)
    public static Address toEntity(AddressDTO dto, User user) {
        if (dto == null) return null;

        Address address = new Address();
        address.setId(dto.getId());
        address.setName(dto.getName());
        address.setStreet(dto.getStreet());
        address.setCity(dto.getCity());
        address.setState(dto.getState());
        address.setPostalCode(dto.getPostalCode());
        address.setCountry(dto.getCountry());
        address.setCountryCode(dto.getCountryCode());
        address.setUser(user);

        return address;
    }

    // Convierte lista de Address a lista de AddressDTO
    public static List<AddressDTO> toDTOList(List<Address> addresses) {
        return addresses.stream()
                .map(AddressMapper::toDTO)
                .collect(Collectors.toList());
    }
}
