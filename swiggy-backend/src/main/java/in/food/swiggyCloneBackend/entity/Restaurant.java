package in.food.swiggyCloneBackend.entity;

import in.food.swiggyCloneBackend.enums.ApprovalStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "restaurants")
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="restaurant_Id")
    private Long restaurantId;

    @OneToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(
            name="owner_id",
            nullable = false,
            unique = true
    )
    private RestaurantOwner owner;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false,unique = true)
    private String fssaiLicense;

    @Column(nullable = false)
    private Integer avgPrepTimeMins;

    @Column(precision = 10, scale = 2)
    private BigDecimal costForTwo;

    @Column(name="is_open",nullable = false)
    private Boolean open=false;

    @Column(length = 2048)
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApprovalStatus approvalStatus =
            ApprovalStatus.PENDING;

    @Column(length = 1000)
    private String description;

    @Column(length = 1000)
    private String rejectionReason;

    @Column(precision = 3, scale = 2)
    private BigDecimal avgRating;

    private String cuisine;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Restaurant() {
    }

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public RestaurantOwner getOwner() {
        return owner;
    }

    public void setOwner(RestaurantOwner owner) {
        this.owner = owner;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFssaiLicense() {
        return fssaiLicense;
    }

    public void setFssaiLicense(String fssaiLicense) {
        this.fssaiLicense = fssaiLicense;
    }

    public Integer getAvgPrepTimeMins() {
        return avgPrepTimeMins;
    }

    public void setAvgPrepTimeMins(Integer avgPrepTimeMins) {
        this.avgPrepTimeMins = avgPrepTimeMins;
    }

    public BigDecimal getCostForTwo() {
        return costForTwo;
    }

    public void setCostForTwo(BigDecimal costForTwo) {
        this.costForTwo = costForTwo;
    }

    public Boolean getOpen() {
        return open;
    }

    public void setOpen(Boolean open) {
        this.open = open;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public ApprovalStatus getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(ApprovalStatus approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public BigDecimal getAvgRating() {
        return avgRating;
    }

    public void setAvgRating(BigDecimal avgRating) {
        this.avgRating = avgRating;
    }

    public String getCuisine() {
        return cuisine;
    }

    public void setCuisine(String cuisine) {
        this.cuisine = cuisine;
    }
}
