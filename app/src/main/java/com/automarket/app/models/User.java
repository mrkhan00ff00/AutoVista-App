package com.automarket.app.models;

public class User {
    public static final String ROLE_GUEST = "GUEST";
    public static final String ROLE_BUYER = "BUYER";
    public static final String ROLE_SELLER = "SELLER";
    public static final String ROLE_ADMIN = "ADMIN";

    private long id;
    private String fullName;
    private String email;
    private String phone;
    private String city;
    private String passwordHash;
    private String role;
    private boolean active;
    private String avatarUri;
    private String createdAt;

    public User() {}

    public User(long id, String fullName, String email, String phone, String city,
                String passwordHash, String role, boolean active, String createdAt) {
        this(id, fullName, email, phone, city, passwordHash, role, active, "", createdAt);
    }

    public User(long id, String fullName, String email, String phone, String city,
                String passwordHash, String role, boolean active, String avatarUri, String createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.city = city;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
        this.avatarUri = avatarUri == null ? "" : avatarUri;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getAvatarUri() { return avatarUri == null ? "" : avatarUri; }
    public void setAvatarUri(String avatarUri) { this.avatarUri = avatarUri == null ? "" : avatarUri; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
