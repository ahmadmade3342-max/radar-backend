# Radar – application Android (Java + XML)

## Ouvrir le projet
1. Android Studio > File > Open > dossier `Radar` (celui qui contient `settings.gradle.kts`).
2. Attendre la synchronisation Gradle. Si Android Studio propose "Upgrade AGP" ou si la version
   `agp` dans `gradle/libs.versions.toml` est refusée, mets la même version que ton projet GLSI_3.
3. Si le SDK 36 manque : SDK Manager > installe "Android 16 (API 36)".

## Lancer avec le backend
- Démarrer le backend Spring Boot (PostgreSQL + variables DB_PASSWORD, JWT_SECRET, MAIL_*, ADMIN_*).
- Émulateur : `BASE_URL = http://10.0.2.2:8080/` (déjà réglé dans `app/build.gradle.kts`).
- Téléphone réel : mets l'IP de ton PC dans `BASE_URL` ET dans `res/xml/network_security_config.xml`.
- Table des lieux (`/api/locations`) : doit contenir au moins un lieu, sinon on ne peut pas créer de créneau.

## Parcours
Inscription -> (admin web accepte) -> code e-mail -> activation -> connexion auto -> créneaux.
Les comptes ADMIN sont refusés dans l'app (interface web).
