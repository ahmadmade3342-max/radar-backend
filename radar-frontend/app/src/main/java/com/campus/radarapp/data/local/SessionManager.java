package com.campus.radarapp.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.campus.radarapp.data.model.UserResponse;
import com.google.gson.Gson;

/**
 * Stocke le jeton JWT et l'utilisateur courant (chiffrés si possible).
 * Les identifiants saisis à l'inscription / connexion échouée ne sont gardés
 * qu'en mémoire (jamais écrits sur le disque) pour rafraîchir le statut
 * et se connecter automatiquement après l'activation.
 */
public class SessionManager {

    private static final String KEY_TOKEN = "token";
    private static final String KEY_USER = "user";

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    private String pendingEmail;
    private String pendingPassword;

    public SessionManager(Context context) {
        prefs = createPrefs(context);
    }

    private static SharedPreferences createPrefs(Context context) {
        try {
            MasterKey key = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            return EncryptedSharedPreferences.create(
                    context,
                    "radar_secure",
                    key,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
        } catch (Exception e) {
            // Repli : si le keystore est indisponible, stockage simple
            return context.getSharedPreferences("radar_plain", Context.MODE_PRIVATE);
        }
    }

    public void save(String token, UserResponse user) {
        prefs.edit().putString(KEY_TOKEN, token).putString(KEY_USER, gson.toJson(user)).apply();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public boolean isLoggedIn() {
        return getToken() != null;
    }

    public UserResponse getUser() {
        String json = prefs.getString(KEY_USER, null);
        return json == null ? null : gson.fromJson(json, UserResponse.class);
    }

    public String getUserId() {
        UserResponse u = getUser();
        return u == null ? null : u.id;
    }

    public void updateUser(UserResponse user) {
        prefs.edit().putString(KEY_USER, gson.toJson(user)).apply();
    }

    public void clear() {
        prefs.edit().clear().apply();
    }

    // --- identifiants en mémoire seulement ---
    public void setPending(String email, String password) {
        pendingEmail = email;
        pendingPassword = password;
    }

    public String getPendingEmail() {
        return pendingEmail;
    }

    public String getPendingPassword() {
        return pendingPassword;
    }

    public boolean hasPending() {
        return pendingEmail != null && pendingPassword != null;
    }

    public void clearPending() {
        pendingEmail = null;
        pendingPassword = null;
    }
}
