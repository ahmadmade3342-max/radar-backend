package com.campus.radarapp.data.model;

public class ActivateRequest {
    public final String email;
    public final String code;

    public ActivateRequest(String email, String code) {
        this.email = email;
        this.code = code;
    }
}
