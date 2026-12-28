package com.ecommerce.addressservice.dto;

import com.ecommerce.addressservice.entity.AddressType;
import java.time.LocalDateTime;

/**
 * Response DTO returned to the client for any address operation.
 */
public class AddressResponse {

    private Long id;
    private Long userId;
    private String fullName;
    private String mobile;
    private String alternateMobile;
    private String houseNumber;
    private String street;
    private String area;
    private String landmark;
    private String city;
    private String district;
    private String state;
    private String pincode;
    private String country;
    private AddressType addressType;
    private Boolean defaultAddress;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public AddressResponse() {}

    // Getters
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getMobile() { return mobile; }
    public String getAlternateMobile() { return alternateMobile; }
    public String getHouseNumber() { return houseNumber; }
    public String getStreet() { return street; }
    public String getArea() { return area; }
    public String getLandmark() { return landmark; }
    public String getCity() { return city; }
    public String getDistrict() { return district; }
    public String getState() { return state; }
    public String getPincode() { return pincode; }
    public String getCountry() { return country; }
    public AddressType getAddressType() { return addressType; }
    public Boolean getDefaultAddress() { return defaultAddress; }
    public Boolean getActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public void setAlternateMobile(String alternateMobile) { this.alternateMobile = alternateMobile; }
    public void setHouseNumber(String houseNumber) { this.houseNumber = houseNumber; }
    public void setStreet(String street) { this.street = street; }
    public void setArea(String area) { this.area = area; }
    public void setLandmark(String landmark) { this.landmark = landmark; }
    public void setCity(String city) { this.city = city; }
    public void setDistrict(String district) { this.district = district; }
    public void setState(String state) { this.state = state; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public void setCountry(String country) { this.country = country; }
    public void setAddressType(AddressType addressType) { this.addressType = addressType; }
    public void setDefaultAddress(Boolean defaultAddress) { this.defaultAddress = defaultAddress; }
    public void setActive(Boolean active) { this.active = active; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
