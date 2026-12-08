package com.campus.radarapp;

import android.app.Application;

import com.campus.radarapp.data.local.SessionManager;
import com.campus.radarapp.data.network.ApiClient;
import com.campus.radarapp.data.network.ApiService;

/** Point d'entrée : crée une seule fois la session et le client réseau. */
public class RadarApp extends Application {

    private static RadarApp instance;
    private static SessionManager session;
    private static ApiService api;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        session = new SessionManager(this);
        api = ApiClient.create(session);
    }

    public static RadarApp get() {
        return instance;
    }

    public static SessionManager session() {
        return session;
    }

    public static ApiService api() {
        return api;
    }
}
