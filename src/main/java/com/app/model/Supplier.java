package com.app.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.util.List;

@Entity
@Table(name = "suppliers")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) // prevents lazy-load crashes
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Supplier name is required")
    @Size(max = 255, message = "Supplier name must not exceed 255 characters")
    private String name;

    @NotBlank(message = "Contact person is required")
    @Size(max = 255, message = "Contact person name must not exceed 255 characters")
    private String contact;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Pattern(regexp = "^[+]?[(]?[0-9]{1,4}[)]?[-\\s.]?[(]?[0-9]{1,4}[)]?[-\\s.]?[0-9]{1,9}$", 
             message = "Phone number format is invalid")
    @Size(max = 50, message = "Phone number must not exceed 50 characters")
    private String phone;

    @Size(max = 500, message = "Address must not exceed 500 characters")
    private String address;

    @DecimalMin(value = "0.0", message = "Rating cannot be negative")
    @DecimalMax(value = "5.0", message = "Rating cannot exceed 5.0")
    private Double rating;       

    @Min(value = 0, message = "Reliability cannot be negative")
    @Max(value = 100, message = "Reliability cannot exceed 100")
    private Integer reliability; 

    @Min(value = 0, message = "On-time delivery cannot be negative")
    @Max(value = 100, message = "On-time delivery cannot exceed 100")
    private Integer onTimeDelivery;

    @Pattern(regexp = "^[A-F]$", message = "Quality score must be A, B, C, D, E, or F")
    @Size(max = 1, message = "Quality score must be a single character")
    private String qualityScore;

    // 🔥 BACK-REFERENCE: Supplier → PurchaseOrders
    @OneToMany(mappedBy = "supplier", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JsonIgnoreProperties({"supplier"})   // prevent infinite recursion
    private List<PurchaseOrder> purchaseOrders;

    // ---------- Getters & Setters ----------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public Integer getReliability() {
        return reliability;
    }

    public void setReliability(Integer reliability) {
        this.reliability = reliability;
    }

    public Integer getOnTimeDelivery() {
        return onTimeDelivery;
    }

    public void setOnTimeDelivery(Integer onTimeDelivery) {
        this.onTimeDelivery = onTimeDelivery;
    }

    public String getQualityScore() {
        return qualityScore;
    }

    public void setQualityScore(String qualityScore) {
        this.qualityScore = qualityScore;
    }

    public List<PurchaseOrder> getPurchaseOrders() {
        return purchaseOrders;
    }

    public void setPurchaseOrders(List<PurchaseOrder> purchaseOrders) {
        this.purchaseOrders = purchaseOrders;
    }

    @Override
    public String toString() {
        return "Supplier{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", contact='" + contact + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", address='" + address + '\'' +
                ", rating=" + rating +
                ", reliability=" + reliability +
                ", onTimeDelivery=" + onTimeDelivery +
                ", qualityScore='" + qualityScore + '\'' +
                ", purchaseOrders=" + purchaseOrders +
                '}';
    }
}
