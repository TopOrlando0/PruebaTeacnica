package com.chakray.prueba.service.impl;

import com.chakray.prueba.model.Address;
import com.chakray.prueba.repository.AddressRepository;
import com.chakray.prueba.service.AddressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;

    public AddressServiceImpl(AddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    @Override
    public Address saveAddress(Address address) {
        // Mantener consistencia bidireccional
        if (address.getUser() != null && !address.getUser().getAddresses().contains(address)) {
            address.getUser().getAddresses().add(address);
        }
        return addressRepository.save(address);
    }

    @Override
    public List<Address> getAllAddresses() {
        return addressRepository.findAll();
    }

    @Override
    public Optional<Address> getAddressById(Long id) {
        return addressRepository.findById(id);
    }

    @Override
    public List<Address> getAddressesByUserId(Long userId) {
        return addressRepository.findByUserId(userId);
    }

    @Override
    public void deleteAddress(Long id) {
        addressRepository.findById(id).ifPresent(addressRepository::delete);
    }
}
