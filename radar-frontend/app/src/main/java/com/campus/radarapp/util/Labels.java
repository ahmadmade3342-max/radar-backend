package com.campus.radarapp.util;

/** Libellés français des énumérations du backend. */
public final class Labels {

    private Labels() {
    }

    public static final String[] SLOT_STATUS = {"AVAILABLE", "QUIET", "IN_CLASS", "BREAK"};

    public static String slotStatus(String s) {
        if (s == null) return "";
        switch (s) {
            case "AVAILABLE": return "Disponible";
            case "QUIET": return "Calme";
            case "IN_CLASS": return "En cours";
            case "BREAK": return "Pause";
            default: return s;
        }
    }

    public static String joinStatus(String s) {
        if (s == null) return "";
        switch (s) {
            case "PENDING": return "En attente";
            case "ACCEPTED": return "Acceptée";
            case "DECLINED": return "Refusée";
            case "CANCELLED": return "Annulée";
            default: return s;
        }
    }

    public static final String[] REPORT_REASONS = {"INAPPROPRIATE", "FAKE_PROFILE", "SPAM", "OTHER"};

    public static String reportReason(String r) {
        switch (r) {
            case "INAPPROPRIATE": return "Comportement inapproprié";
            case "FAKE_PROFILE": return "Faux profil";
            case "SPAM": return "Spam";
            default: return "Autre";
        }
    }

    public static String cohort(String filiere, int niveau) {
        return filiere + " · Année " + niveau;
    }
}
