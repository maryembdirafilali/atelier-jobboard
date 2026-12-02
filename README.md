# Atelier Jobboard - Backend

Backend Java Spring Boot composé de services indépendants. Chaque service possède son propre `pom.xml`.

## Services

| Service | Port | Documentation |
|---|---:|---|
| Eureka Server | 8761 | http://localhost:8761 |
| Candidat | 8081 | http://localhost:8081/swagger-ui.html |
| Job | 8082 | http://localhost:8082/swagger-ui.html |
| Canditature | 8085 | http://localhost:8085/swagger-ui.html |
| API Gateway | 9090 | Routes vers les services enregistrés dans Eureka |

## Démarrage

1. Démarrer MySQL sur `localhost:3306` et créer la base `job_db` avec `microservices/job/database/job_db.sql`.
2. Démarrer `eureka-server`.
3. Démarrer `microservices/candidat` et `microservices/job`.
4. Attendre leur enregistrement dans Eureka, puis démarrer `microservices/canditature`.
5. Démarrer `gateway` si l'accès via la passerelle est nécessaire.

Depuis le dossier du service à démarrer, lancer `mvnw.cmd spring-boot:run` sous Windows (ou `./mvnw spring-boot:run` sous Linux/macOS).

## Candidatures

Le service `canditature` utilise H2 en mémoire et appelle `CANDIDAT` et `JOB` par OpenFeign. Pour tester une candidature, vérifier d'abord que les deux services distants sont disponibles dans Eureka, puis utiliser Swagger sur le port 8085 et `POST /mic3/candidature/applications`.

Une candidature nécessite un candidat existant, un job existant et disponible. Un candidat ne peut postuler qu'une fois au même job, et la date de candidature ne peut pas être dans le futur.
