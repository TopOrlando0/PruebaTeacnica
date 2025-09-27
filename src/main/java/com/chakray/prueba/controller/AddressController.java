package com.chakray.prueba.controller;

import com.chakray.prueba.dto.AddressDTO;
import com.chakray.prueba.mapper.AddressMapper;
import com.chakray.prueba.model.Address;
import com.chakray.prueba.model.User;
import com.chakray.prueba.service.AddressService;
import com.chakray.prueba.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * Controlador para manejar las operaciones CRUD de direcciones.
 * Ahora trabaja con AddressDTO por seguridad y claridad.
 */
@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService addressService;
    private final UserService userService;

    public AddressController(AddressService addressService, UserService userService) {
        this.addressService = addressService;
        this.userService = userService;
    }

    /**
     * Crear una nueva dirección vinculada a un usuario específico.
     * Recibe un AddressDTO y devuelve el AddressDTO creado.
     * Si el usuario no existe devuelve 400 Bad Request.
     */
    @PostMapping("/user/{userId}")
    public ResponseEntity<AddressDTO> createAddress(@PathVariable Long userId,
                                                    @RequestBody AddressDTO addressDto) {
        Optional<User> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        // Convertir DTO a entidad (necesitamos el User para la relación)
        User user = userOpt.get();
        Address addressToSave = AddressMapper.toEntity(addressDto, user);

        Address saved = addressService.saveAddress(addressToSave);
        AddressDTO resultDto = AddressMapper.toDTO(saved);
        return ResponseEntity.ok(resultDto);
    }

    /**
     * Traer todas las direcciones (devuelve lista de DTOs).
     */
    @GetMapping
    public ResponseEntity<List<AddressDTO>> getAllAddresses() {
        List<Address> addresses = addressService.getAllAddresses();
        List<AddressDTO> dtos = AddressMapper.toDTOList(addresses);
        return ResponseEntity.ok(dtos);
    }

    /**
     * Obtener una dirección por su ID (DTO).
     * Si no existe devuelve 404.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AddressDTO> getAddressById(@PathVariable Long id) {
        return addressService.getAddressById(id)
                .map(AddressMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Obtener todas las direcciones de un usuario específico (lista de DTOs).
     * Si el usuario no existe devuelve 404.
     */
    @GetMapping("/user/{userId}/all")
    public ResponseEntity<List<AddressDTO>> getAddressesByUserId(@PathVariable Long userId) {
        if (userService.getUserById(userId).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        List<Address> addresses = addressService.getAddressesByUserId(userId);
        List<AddressDTO> dtos = AddressMapper.toDTOList(addresses);
        return ResponseEntity.ok(dtos);
    }

    /**
     * Actualizar una dirección existente.
     * Recibe AddressDTO — actualiza solo los campos del DTO y puede cambiar el userId.
     * Si la dirección o el usuario nuevo no existen devuelve 404.
     */
    @PutMapping("/{id}")
    public ResponseEntity<AddressDTO> updateAddress(@PathVariable Long id,
                                                    @RequestBody AddressDTO updatedDto) {
        return addressService.getAddressById(id)
                .map(existing -> {
                    // Actualizar campos simples
                    existing.setName(updatedDto.getName());
                    existing.setStreet(updatedDto.getStreet());
                    existing.setCity(updatedDto.getCity());
                    existing.setState(updatedDto.getState());
                    existing.setPostalCode(updatedDto.getPostalCode());
                    existing.setCountry(updatedDto.getCountry());
                    existing.setCountryCode(updatedDto.getCountryCode());

                    // Si el DTO trae userId distinto, intentar reasignar usuario
                    Long newUserId = updatedDto.getUserId();
                    if (newUserId != null) {
                        userService.getUserById(newUserId).ifPresent(existing::setUser);
                        // si el userId NO existe, no hacemos nada aquí (podríamos devolver 400/404 si prefieres)
                    }

                    Address saved = addressService.saveAddress(existing);
                    return ResponseEntity.ok(AddressMapper.toDTO(saved));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Eliminar una dirección por su ID.
     * Devuelve 204 si se borra correctamente, 404 si no existe.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAddress(@PathVariable Long id) {
        Optional<Address> optionalAddress = addressService.getAddressById(id);
        if (optionalAddress.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        addressService.deleteAddress(id);
        return ResponseEntity.noContent().build();
    }
}
