# JobBoard - projet pret a executer

## Prerequis (a installer une seule fois)
| Outil | Version | Verifier avec |
|---|---|---|
| JDK | 17 ou 21 | `java -version` |
| Node.js | 18 ou plus | `node -v` |
| Python | 3.10 ou plus | `python --version` |

Maven n'est PAS a installer : chaque service Java contient `mvnw` (necessite Internet au premier lancement).
MySQL n'est PAS necessaire : le service `job` demarre par defaut avec une base H2 en memoire.

## Lancement automatique
- **Windows** : double-clic sur `scripts\START-ALL.bat` (7 fenetres s'ouvrent, ~2 minutes).
- **Linux / Mac** : `./scripts/start-all.sh` (logs dans `logs/`, arret avec `./scripts/stop-all.sh`).

## Lancement manuel (ordre obligatoire)
| # | Service | Port | Commande (depuis son dossier) |
|---|---|---|---|
| 1 | eureka | 8761 | `mvnw spring-boot:run` |
| 2 | microservices/candidat | 8081 | `mvnw spring-boot:run` |
| 3 | microservices/job | 8082 | `mvnw spring-boot:run -Dspring-boot.run.profiles=h2` |
| 4 | microservices/canditature | 8085 | `mvnw spring-boot:run` |
| 5 | microservices/meeting | 8083 | `npm install` puis `npm start` |
| 6 | microservices/notification | 8084 | `python -m venv .venv`, activer, `pip install -r requirements.txt`, `uvicorn app.main:app --port 8084` |
| 7 | apigateway | 8080 | `mvnw spring-boot:run` |

(Sous Linux/Mac : `./mvnw` au lieu de `mvnw`.)

## Verification
- Eureka : http://localhost:8761 -> les 6 services doivent etre UP
- Swagger : http://localhost:8081/swagger-ui.html (candidat), :8082 (job), :8085 (canditature), :8083/swagger-ui (meeting), :8084/swagger-ui (notification)
- Via la gateway (8080) : `/mic1/**` candidat, `/mic3/**` canditature, `/api/jobs/**` et `/api/categories/**` job, `/api/meetings/**`, `/api/notifications/**`

## Utiliser MySQL a la place de H2 (optionnel)
1. Demarrer MySQL (root, sans mot de passe) et executer `microservices/job/job_db.sql`
2. Lancer job SANS le profil : `mvnw spring-boot:run`

## Dans IntelliJ
Ne pas ouvrir le dossier entier. Faire File > Open sur chaque service (dossier contenant `pom.xml`),
ou ouvrir `jobboard` puis, dans l'onglet Maven, "+" -> choisir chaque `pom.xml`. JDK 17 ou 21.

## Problemes frequents
- `Port already in use` : un service tourne deja, fermez-le.
- Un service absent d'Eureka : attendre 30 s, il s'enregistre apres son demarrage.
- Maven ne telecharge rien : verifier la connexion Internet / le proxy.
