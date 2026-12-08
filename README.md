# Radar

Monorepo du projet Radar de présence Campus.

- [`radar-backend/`](radar-backend/) : API REST Spring Boot et PostgreSQL. Voir [son guide d'installation](radar-backend/README-backend.md).
- [`radar-frontend/`](radar-frontend/) : application Android Java/XML. Voir [son guide Android](radar-frontend/README.md).
- [`radar-frontend/mockups/`](radar-frontend/mockups/) : maquettes HTML des interfaces.

Pour lancer l'API, configure les variables d'environnement indiquées dans le README du backend, puis exécute `./mvnw spring-boot:run` depuis `radar-backend`. Dans l'émulateur Android, l'application contacte l'API via `http://10.0.2.2:8080/`.
