package com.campus.radarapp.data.model;

public class RegisterRequest {
    public final String email;
    public final String displayName;
    public final String password;
    public final String filiere;
    public final int niveau;

    public RegisterRequest(String email, String displayName, String password, String filiere, int niveau) {
        this.email = email;
        this.displayName = displayName;
        this.password = password;
        this.filiere = filiere;
        this.niveau = niveau;
    }
}
