package com.ecommerce.addressservice.dto;

import com.ecommerce.addressservice.entity.AddressType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for adding or updating an address.
 * userId is intentionally absent — it is extracted from the JWT token.
 */
public class AddressRequest {

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Full name must be at most 100 characters")
    private String fullName;

    @NotBlank(message = "Mobile number is required")
    @Pattern(
        regexp = "^[6-9]\\d{9}$",
        message = "Enter a valid 10-digit Indian mobile number starting with 6, 7, 8, or 9"
    )
    private String mobile;

    @Pattern(
        regexp = "^$|^[6-9]\\d{9}$",
        message = "Alternate mobile must be a valid 10-digit Indian mobile number"
    )
    private String alternateMobile;

    @NotBlank(message = "House/Flat number is required")
    @Size(max = 50, message = "House number must be at most 50 characters")
    private String houseNumber;

    @NotBlank(message = "Street is required")
    @Size(max = 200, message = "Street must be at most 200 characters")
    private String street;

    @Size(max = 100, message = "Area must be at most 100 characters")
    private String area;

    @Size(max = 100, message = "Landmark must be at most 100 characters")
    private String landmark;

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must be at most 100 characters")
    private String city;

    @Size(max = 100, message = "District must be at most 100 characters")
    private String district;

    @NotBlank(message = "State is required")
    @Size(max = 100, message = "State must be at most 100 characters")
    private String state;

    @NotBlank(message = "Country is required")
    @Size(max = 100, message = "Country must be at most 100 characters")
    private String country = "India";

    @NotBlank(message = "Pincode is required")
    @Pattern(
        regexp = "^[1-9][0-9]{5}$",
        message = "Enter a valid 6-digit Indian pincode"
    )
    private String pincode;

    @NotNull(message = "Address type is required (HOME, OFFICE, or OTHER)")
    private AddressType addressType;

    public AddressRequest() {}

    // Getters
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
    public String getCountry() { return country; }
    public String getPincode() { return pincode; }
    public AddressType getAddressType() { return addressType; }

    // Setters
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
    public void setCountry(String country) { this.country = country; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public void setAddressType(AddressType addressType) { this.addressType = addressType; }
}
