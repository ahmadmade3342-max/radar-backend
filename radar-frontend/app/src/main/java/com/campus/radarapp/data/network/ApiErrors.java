package com.campus.radarapp.data.network;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/** Transforme les codes HTTP en messages français lisibles. */
public final class ApiErrors {

    private ApiErrors() {
    }

    public static String message(int code, String rawBody) {
        switch (code) {
            case 0:
                return "Serveur injoignable. Vérifie ta connexion et que le backend est lancé.";
            case 400:
            case 409:
            case 422: {
                String server = extract(rawBody);
                if (server != null) return server;
                return code == 409
                        ? "Action impossible : conflit avec l'état actuel."
                        : "Données invalides. Vérifie les champs saisis.";
            }
            case 401:
                return "Identifiants incorrects ou session expirée.";
            case 403:
                return "Accès refusé.";
            case 404:
                return "Élément introuvable (il a peut-être été supprimé).";
            case 429:
                return "Trop de tentatives. Réessaie plus tard.";
            default:
                if (code >= 500) return "Erreur du serveur. Réessaie dans un instant.";
                return "Erreur inattendue (" + code + ").";
        }
    }

    /** Lit le champ "message" du JSON d'erreur Spring s'il existe. */
    private static String extract(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        try {
            JsonObject o = JsonParser.parseString(raw).getAsJsonObject();
            if (o.has("message") && !o.get("message").isJsonNull()) {
                String m = o.get("message").getAsString();
                if (!m.trim().isEmpty()) return m;
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
