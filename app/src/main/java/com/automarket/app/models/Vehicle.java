package com.automarket.app.models;

public class Vehicle {
    public static final String APPROVAL_PENDING = "PENDING";
    public static final String APPROVAL_APPROVED = "APPROVED";
    public static final String APPROVAL_REJECTED = "REJECTED";

    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_SOLD = "SOLD";
    public static final String STATUS_INACTIVE = "INACTIVE";

    public static final String CONDITION_USED = "Used";
    public static final String CONDITION_NEW = "New";
    public static final String CONDITION_CERTIFIED = "Certified";

    private long id;
    private long sellerId;
    private String sellerName;
    private String sellerPhone;
    private String sellerAvatar;
    private String brand;
    private String model;
    private String title;
    private int year;
    private long pricePkr;
    private int mileageKm;
    private String fuelType;
    private String transmission;
    private String engineCc;
    private String category;
    private String conditionLabel;
    private String city;
    private String locationDetail;
    private double latitude;
    private double longitude;
    private String description;
    private String imageResName;
    private String imageUri;
    private double rating;
    private int viewsCount;
    private String approvalStatus;
    private String listingStatus;
    private boolean featured;
    private String createdAt;

    public Vehicle() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSellerId() { return sellerId; }
    public void setSellerId(long sellerId) { this.sellerId = sellerId; }

    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }

    public String getSellerPhone() { return sellerPhone; }
    public void setSellerPhone(String sellerPhone) { this.sellerPhone = sellerPhone; }

    public String getSellerAvatar() { return sellerAvatar == null ? "" : sellerAvatar; }
    public void setSellerAvatar(String sellerAvatar) { this.sellerAvatar = sellerAvatar == null ? "" : sellerAvatar; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public long getPricePkr() { return pricePkr; }
    public void setPricePkr(long pricePkr) { this.pricePkr = pricePkr; }

    public int getMileageKm() { return mileageKm; }
    public void setMileageKm(int mileageKm) { this.mileageKm = mileageKm; }

    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }

    public String getTransmission() { return transmission; }
    public void setTransmission(String transmission) { this.transmission = transmission; }

    public String getEngineCc() { return engineCc; }
    public void setEngineCc(String engineCc) { this.engineCc = engineCc; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getConditionLabel() {
        return conditionLabel == null || conditionLabel.isEmpty() ? "Used" : conditionLabel;
    }
    public void setConditionLabel(String conditionLabel) { this.conditionLabel = conditionLabel; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getLocationDetail() {
        return locationDetail == null || locationDetail.isEmpty() ? city : locationDetail;
    }
    public void setLocationDetail(String locationDetail) { this.locationDetail = locationDetail; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageResName() { return imageResName; }
    public void setImageResName(String imageResName) { this.imageResName = imageResName; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getViewsCount() { return viewsCount; }
    public void setViewsCount(int viewsCount) { this.viewsCount = viewsCount; }

    public String getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }

    public String getListingStatus() { return listingStatus; }
    public void setListingStatus(String listingStatus) { this.listingStatus = listingStatus; }

    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
