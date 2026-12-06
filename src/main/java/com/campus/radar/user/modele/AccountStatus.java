package com.campus.radar.user.modele;

public enum AccountStatus {
    PENDING,    // inscrit, en attente de validation par l'admin
    APPROVED,   // validé par l'admin, code d'activation envoyé
    ACTIVE,     // code saisi, accès aux créneaux
    REJECTED,   // refusé par l'admin
    SUSPENDED   // suspendu par l'admin
}