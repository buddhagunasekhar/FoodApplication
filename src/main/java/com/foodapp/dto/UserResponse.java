package com.foodapp.dto;

import com.foodapp.model.User;

import java.sql.Timestamp;

// Never send the password hash back to the client - this is the safe
// "view" of a User that all auth/admin endpoints return.
public class UserResponse {
    private int userId;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private String role;
    private Timestamp createdAt;

    public static UserResponse from(User u) {
        UserResponse dto = new UserResponse();
        dto.userId = u.getUserId();
        dto.fullName = u.getFullName();
        dto.email = u.getEmail();
        dto.phone = u.getPhone();
        dto.address = u.getAddress();
        dto.role = u.getRole();
        dto.createdAt = u.getCreatedAt();
        return dto;
    }

    public int getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public String getRole() {
        return role;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }
}
