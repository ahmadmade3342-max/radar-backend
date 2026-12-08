# Radar – Backend (Spring Boot)

API REST du projet **Radar de présence Campus** : les étudiants publient des créneaux de révision sur le campus,
les autres demandent à les rejoindre, et un administrateur valide les inscriptions et traite les signalements.

## Technologies
- Java 17, Spring Boot 4.2, Spring Security (JWT sans état), Spring Data JPA / Hibernate
- PostgreSQL
- Envoi d'e-mails par SMTP (code d'activation)
- Architecture modulaire : `user`, `auth`, `admin`, `slot`, `joinrequest`, `moderation`, `config`
  (chaque module a son modèle, son repository, son service et son contrôleur)

## Prérequis
- JDK 17
- PostgreSQL (port 5432)
- Un compte SMTP (ex. Gmail avec mot de passe d'application) pour l'envoi du code d'activation

## Installation
1. Crée la base et l'utilisateur PostgreSQL :
   ```sql
   CREATE USER radar_user WITH PASSWORD 'ton_mot_de_passe';
   CREATE DATABASE radar_campus OWNER radar_user;
   ```
   Les tables sont créées automatiquement au démarrage (`ddl-auto=update`).
2. Définis les variables d'environnement (aucun secret n'est écrit dans le code) :

   | Variable | Rôle |
   |---|---|
   | `DB_PASSWORD` | mot de passe de `radar_user` |
   | `JWT_SECRET` | clé de signature des jetons (longue chaîne aléatoire, 32 caractères minimum) |
   | `MAIL_HOST`, `MAIL_PORT` (587 par défaut) | serveur SMTP |
   | `MAIL_USERNAME`, `MAIL_PASSWORD` | identifiants SMTP |
   | `MAIL_FROM` | expéditeur (facultatif) |
   | `ADMIN_EMAIL`, `ADMIN_PASSWORD` | création du premier compte administrateur au démarrage |
   | `ADMIN_DISPLAY_NAME` | nom de l'admin (facultatif) |

   PowerShell :
   ```powershell
   $env:DB_PASSWORD="..."; $env:JWT_SECRET="..."
   $env:MAIL_HOST="smtp.gmail.com"; $env:MAIL_USERNAME="..."; $env:MAIL_PASSWORD="..."
   $env:ADMIN_EMAIL="admin@test.com"; $env:ADMIN_PASSWORD="MotDePasseAdmin123"
   ```
3. Lance l'application :
   ```
   ./mvnw spring-boot:run
   ```
   Le serveur écoute sur `http://localhost:8080`. Les lieux du campus sont créés automatiquement au démarrage.

## Tests
```
./mvnw test
```
`RadarApplicationTests` nécessite PostgreSQL et les variables ci-dessus ; `-Dtest=UserServiceTest` lance un test isolé.

## Cycle de vie d'un compte
`PENDING` → (admin approuve, code à 6 chiffres envoyé par e-mail, valable 48 h, 5 essais) `APPROVED`
→ (activation) `ACTIVE`. Un compte peut aussi être `REJECTED` (avec motif, nouvelle demande possible, 3 par jour)
ou `SUSPENDED`. Seuls les comptes `ACTIVE` peuvent se connecter.

## Endpoints principaux
**Publics** : `POST /api/auth/register`, `/login`, `/status`, `/activate`

**Étudiant (JWT)** :
- `GET /api/me`, `PUT /api/me/password`
- `GET|POST /api/slots`, `GET|PUT|DELETE /api/slots/{id}`, `GET /api/locations`
- `POST|GET /api/slots/{id}/join-requests`, `DELETE /api/join-requests/{id}`, `POST /api/join-requests/{id}/decision`
- `POST|DELETE /api/blocks/{userId}`, `POST /api/reports`

**Administrateur (JWT, rôle ADMIN)** :
- `GET /api/admin/users/pending`, `POST /api/admin/users/{id}/approve | reject | suspend | reactivate`
- `GET /api/admin/reports/open`, `POST /api/admin/reports/{id}/resolve`
- `GET /api/admin/audit-logs`

## Sécurité
Mots de passe hachés (BCrypt), jetons JWT d'une heure invalidables (`tokenVersion`), le lieu et la note d'un créneau
ne sont renvoyés qu'à son créateur et aux participants acceptés, blocage mutuel entre étudiants, journal d'audit des
actions d'administration.

## Parcours de test rapide
1. Démarre le backend (admin créé via `ADMIN_EMAIL`).
2. Dans l'app Android, envoie une demande d'inscription.
3. Postman : `POST /api/auth/login` avec l'admin, puis `GET /api/admin/users/pending`
   et `POST /api/admin/users/{id}/approve` (en-tête `Authorization: Bearer <token>`).
4. L'étudiant reçoit le code par e-mail et l'active dans l'app.

## Limites connues
Pas d'interface web d'administration (Postman), pas de « mot de passe oublié », pas de nouvel envoi d'un code expiré,
pas de liste des demandes envoyées par un étudiant ni des utilisateurs bloqués.
