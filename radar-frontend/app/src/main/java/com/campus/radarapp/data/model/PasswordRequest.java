package com.campus.radarapp.data.model;

public class PasswordRequest {
    public final String currentPassword;
    public final String newPassword;

    public PasswordRequest(String currentPassword, String newPassword) {
        this.currentPassword = currentPassword;
        this.newPassword = newPassword;
    }
}
