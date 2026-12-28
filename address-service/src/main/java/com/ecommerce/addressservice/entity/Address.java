package com.ecommerce.addressservice.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Address entity — production-grade saved address for a customer.
 *
 * Key design decisions:
 * - userId is NEVER accepted from the frontend; always extracted from JWT.
 * - Soft delete: active=false instead of physical DELETE (preserves history).
 * - JPA Auditing manages createdAt / updatedAt automatically.
 * - Only one address per user can be default (enforced in service layer).
 */
@Entity
@Table(
    name = "addresses",
    indexes = {
        @Index(name = "idx_addr_user_id", columnList = "userId"),
        @Index(name = "idx_addr_user_default", columnList = "userId, defaultAddress"),
        @Index(name = "idx_addr_user_active", columnList = "userId, active")
    }
)
@EntityListeners(AuditingEntityListener.class)
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Populated from JWT — frontend never sends this. */
    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, length = 15)
    private String mobile;

    @Column(length = 15)
    private String alternateMobile;

    @Column(nullable = false, length = 50)
    private String houseNumber;

    @Column(nullable = false, length = 200)
    private String street;

    @Column(length = 100)
    private String area;

    @Column(length = 100)
    private String landmark;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(length = 100)
    private String district;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(nullable = false, length = 100)
    private String country;

    @Column(nullable = false, length = 6)
    private String pincode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AddressType addressType;

    /** Only one address per user can be true at a time. */
    @Column(nullable = false)
    private Boolean defaultAddress = false;

    /** Soft delete flag — never physically delete addresses. */
    @Column(nullable = false)
    private Boolean active = true;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public Address() {}

    // ── Getters ───────────────────────────────────────────────────────────────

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
    public String getCountry() { return country; }
    public String getPincode() { return pincode; }
    public AddressType getAddressType() { return addressType; }
    public Boolean getDefaultAddress() { return defaultAddress; }
    public Boolean getActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // ── Setters ───────────────────────────────────────────────────────────────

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
    public void setCountry(String country) { this.country = country; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public void setAddressType(AddressType addressType) { this.addressType = addressType; }
    public void setDefaultAddress(Boolean defaultAddress) { this.defaultAddress = defaultAddress; }
    public void setActive(Boolean active) { this.active = active; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
