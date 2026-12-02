# canditature : microservice de candidatures (Atelier 3, communication synchrone)

Microservice **consommateur** du projet JobBoard : il permet à un candidat de postuler à une offre.
Il ne possède ni les candidats ni les offres : il les demande par HTTP avec **OpenFeign**, en les retrouvant
**par leur nom dans Eureka** (aucune URL ni port écrit en dur).

| Composant | Port | Nom Eureka | Rôle |
|---|---|---|---|
| Eureka Server | 8761 | – | Annuaire |
| candidat | 8081 | CANDIDAT | Fournisseur (H2) |
| job | 8082 | JOB | Fournisseur (MySQL `job_db`) |
| **canditature** | **8085** | **CANDITATURE** | **Consommateur (H2 propre)** |

Spring Boot 3.2.5 · Spring Cloud 2023.0.4 · Java 17 (mêmes versions que candidat et job).

## Lancer

Ordre : MySQL (job) → Eureka → candidat et job → canditature. Attendre jusqu'à 30 s que CANDIDAT et JOB
apparaissent dans http://localhost:8761.

```bash
./mvnw spring-boot:run          # Windows : mvnw.cmd spring-boot:run
./mvnw test                     # tests des règles métier (candidat et job simulés)
```

Swagger : http://localhost:8085/swagger-ui.html · Console H2 : http://localhost:8085/h2 (`jdbc:h2:mem:candidature_db`, user `sa`).
Deuxième instance (bonus) : `$env:SERVER_PORT=8095; ./mvnw spring-boot:run` (PowerShell).

## Clients Feign

```java
@FeignClient(name = "CANDIDAT") interface CandidatClient { @GetMapping("/mic1/candidates/{id}") Candidate findById(@PathVariable("id") Long id); }
@FeignClient(name = "JOB")      interface JobClient      { @GetMapping("/api/jobs/{id}")        JobDto    findById(@PathVariable("id") Long id); }
```

## API : `/mic3/candidature/applications`

| Méthode | URL | Description |
|---|---|---|
| GET | `/applications?candidateId=&jobId=` | Liste (identifiants seulement) |
| GET | `/applications/{id}` | Candidature enrichie (2 appels Feign) |
| POST | `/applications` | Postuler (règles 1 à 5) |
| PUT | `/applications/{id}` | Modifier motivation et/ou date |
| DELETE | `/applications/{id}` | Retirer |

Démo Feign : `GET /mic3/candidature/candidat/{id}` et `GET /mic3/candidature/job/{id}`.

## Règles du POST et codes d'erreur

| # | Règle | Code | Où |
|---|---|---|---|
| 5 | `applicationDate` non future | 400 | local |
| 4 | une seule candidature par (candidateId, jobId) | 409 | local |
| 1 | le candidat existe | 404 | Feign |
| 2 | le job existe | 404 | Feign |
| 3 | le job est disponible | 409 | Feign |

Erreurs distantes : service introuvable → **404** · service arrêté ou absent d'Eureka → **503** ·
JSON illisible pour le DTO → **502**. Corps d'erreur au format `application/problem+json`.

## Tests à réaliser

| N° | Scénario | Résultat |
|---|---|---|
| 1 | Postuler avec un candidat et un job existants | 201 |
| 2 | Postuler une deuxième fois au même job | 409 |
| 3 | Fermer le job (`PATCH /api/jobs/{id}/availability?available=false`) puis postuler | 409 |
| 4 | Postuler avec un `candidateId` inexistant | 404 |
| 5 | Arrêter candidat, attendre son retrait d'Eureka (~90 s), puis postuler | 503 |
| 6 | Console de canditature : lignes `---> GET http://CANDIDAT/...` | appels Feign visibles |

## Captures

- `screenshots/eureka.png` : dashboard Eureka (CANDIDAT, JOB, CANDITATURE)
- `screenshots/post-201.png` : un POST réussi
- `screenshots/post-409.png` : un cas 409

## Équipe

(noms de l'équipe)
