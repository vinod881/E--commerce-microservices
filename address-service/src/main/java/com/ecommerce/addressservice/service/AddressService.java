package com.ecommerce.addressservice.service;

import com.ecommerce.addressservice.dto.AddressRequest;
import com.ecommerce.addressservice.dto.AddressResponse;
import com.ecommerce.addressservice.entity.Address;
import com.ecommerce.addressservice.exception.AddressNotFoundException;
import com.ecommerce.addressservice.repository.AddressRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic for address management.
 *
 * Enforces production rules:
 * 1. Multiple addresses per user supported.
 * 2. Exactly one default address per user at any time.
 * 3. Soft delete only (`active = false`).
 * 4. User data isolation (IDOR protection).
 * 5. Auto-promotion of next active address when default is deleted.
 */
@Service
public class AddressService {

    private static final Logger log = LoggerFactory.getLogger(AddressService.class);

    @Autowired
    private AddressRepository addressRepository;

    @Transactional
    public AddressResponse addAddress(Long userId, AddressRequest request) {
        boolean isFirstAddress = addressRepository.countByUserIdAndActiveTrue(userId) == 0;

        Address address = new Address();
        address.setUserId(userId);
        address.setFullName(request.getFullName());
        address.setMobile(request.getMobile());
        address.setAlternateMobile(request.getAlternateMobile());
        address.setHouseNumber(request.getHouseNumber());
        address.setStreet(request.getStreet());
        address.setArea(request.getArea());
        address.setLandmark(request.getLandmark());
        address.setCity(request.getCity());
        address.setDistrict(request.getDistrict());
        address.setState(request.getState());
        address.setCountry(request.getCountry() != null ? request.getCountry() : "India");
        address.setPincode(request.getPincode());
        address.setAddressType(request.getAddressType());
        address.setDefaultAddress(isFirstAddress);
        address.setActive(true);

        Address saved = addressRepository.save(address);
        log.info("Address {} added for user {}", saved.getId(), userId);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> getAllAddresses(Long userId) {
        return addressRepository.findByUserIdAndActiveTrueOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AddressResponse getDefaultAddress(Long userId) {
        return addressRepository.findByUserIdAndDefaultAddressTrueAndActiveTrue(userId)
                .map(this::toResponse)
                .orElseThrow(() -> new AddressNotFoundException(
                        "No default address found. Please set a default address."));
    }

    @Transactional(readOnly = true)
    public AddressResponse getAddressById(Long addressId, Long userId) {
        Address address = findActiveAddressForUser(addressId, userId);
        return toResponse(address);
    }

    @Transactional
    public AddressResponse updateAddress(Long addressId, Long userId, AddressRequest request) {
        Address address = findActiveAddressForUser(addressId, userId);

        address.setFullName(request.getFullName());
        address.setMobile(request.getMobile());
        address.setAlternateMobile(request.getAlternateMobile());
        address.setHouseNumber(request.getHouseNumber());
        address.setStreet(request.getStreet());
        address.setArea(request.getArea());
        address.setLandmark(request.getLandmark());
        address.setCity(request.getCity());
        address.setDistrict(request.getDistrict());
        address.setState(request.getState());
        if (request.getCountry() != null) {
            address.setCountry(request.getCountry());
        }
        address.setPincode(request.getPincode());
        address.setAddressType(request.getAddressType());

        Address updated = addressRepository.save(address);
        log.info("Address {} updated for user {}", addressId, userId);
        return toResponse(updated);
    }

    @Transactional
    public AddressResponse setDefaultAddress(Long addressId, Long userId) {
        Address address = findActiveAddressForUser(addressId, userId);

        // Clear all existing defaults for this user
        addressRepository.clearDefaultForUser(userId);

        // Set new default
        address.setDefaultAddress(true);
        Address updated = addressRepository.save(address);

        log.info("Address {} set as default for user {}", addressId, userId);
        return toResponse(updated);
    }

    @Transactional
    public void deleteAddress(Long addressId, Long userId) {
        Address address = findActiveAddressForUser(addressId, userId);
        boolean wasDefault = Boolean.TRUE.equals(address.getDefaultAddress());

        // Soft delete
        address.setActive(false);
        address.setDefaultAddress(false);
        addressRepository.save(address);
        log.info("Address {} soft-deleted for user {}", addressId, userId);

        // Auto-promote next active address as default if deleted one was default
        if (wasDefault) {
            List<Address> remaining = addressRepository.findByUserIdAndActiveTrueOrderByCreatedAtDesc(userId);
            if (!remaining.isEmpty()) {
                Address next = remaining.get(0);
                next.setDefaultAddress(true);
                addressRepository.save(next);
                log.info("Address {} auto-promoted to default for user {}", next.getId(), userId);
            }
        }
    }

    private Address findActiveAddressForUser(Long addressId, Long userId) {
        return addressRepository.findByIdAndUserIdAndActiveTrue(addressId, userId)
                .orElseThrow(() -> new AddressNotFoundException(
                        "Address not found or you do not have permission to access it."));
    }

    public AddressResponse toResponse(Address address) {
        AddressResponse response = new AddressResponse();
        response.setId(address.getId());
        response.setUserId(address.getUserId());
        response.setFullName(address.getFullName());
        response.setMobile(address.getMobile());
        response.setAlternateMobile(address.getAlternateMobile());
        response.setHouseNumber(address.getHouseNumber());
        response.setStreet(address.getStreet());
        response.setArea(address.getArea());
        response.setLandmark(address.getLandmark());
        response.setCity(address.getCity());
        response.setDistrict(address.getDistrict());
        response.setState(address.getState());
        response.setCountry(address.getCountry());
        response.setPincode(address.getPincode());
        response.setAddressType(address.getAddressType());
        response.setDefaultAddress(address.getDefaultAddress());
        response.setActive(address.getActive());
        response.setCreatedAt(address.getCreatedAt());
        response.setUpdatedAt(address.getUpdatedAt());
        return response;
    }
}
