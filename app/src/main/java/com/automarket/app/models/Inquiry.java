package com.automarket.app.models;

public class Inquiry {
    private long id;
    private long vehicleId;
    private String vehicleTitle;
    private String vehicleImageRes;
    private String vehicleImageUri;
    private long buyerId;
    private String buyerName;
    private String buyerPhone;
    private long sellerId;
    private String sellerName;
    private String message;
    private String sellerReply;
    private String status;
    private String createdAt;

    public Inquiry() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getVehicleId() { return vehicleId; }
    public void setVehicleId(long vehicleId) { this.vehicleId = vehicleId; }

    public String getVehicleTitle() { return vehicleTitle; }
    public void setVehicleTitle(String vehicleTitle) { this.vehicleTitle = vehicleTitle; }

    public String getVehicleImageRes() { return vehicleImageRes; }
    public void setVehicleImageRes(String vehicleImageRes) { this.vehicleImageRes = vehicleImageRes; }

    public String getVehicleImageUri() { return vehicleImageUri; }
    public void setVehicleImageUri(String vehicleImageUri) { this.vehicleImageUri = vehicleImageUri; }

    public long getBuyerId() { return buyerId; }
    public void setBuyerId(long buyerId) { this.buyerId = buyerId; }

    public String getBuyerName() { return buyerName; }
    public void setBuyerName(String buyerName) { this.buyerName = buyerName; }

    public String getBuyerPhone() { return buyerPhone; }
    public void setBuyerPhone(String buyerPhone) { this.buyerPhone = buyerPhone; }

    public long getSellerId() { return sellerId; }
    public void setSellerId(long sellerId) { this.sellerId = sellerId; }

    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getSellerReply() { return sellerReply; }
    public void setSellerReply(String sellerReply) { this.sellerReply = sellerReply; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
