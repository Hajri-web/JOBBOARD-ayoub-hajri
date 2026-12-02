#!/usr/bin/env bash
# Lance tous les services en arriere-plan. Logs dans ./logs/  -  Arret : scripts/stop-all.sh
cd "$(dirname "$0")/.." || exit 1
mkdir -p logs; : > logs/pids
run(){ name=$1; dir=$2; shift 2; (cd "$dir" && "$@" > "$OLDPWD/logs/$name.log" 2>&1 & echo $! >> "$OLDPWD/logs/pids"); echo "-> $name"; }
run eureka eureka ./mvnw spring-boot:run;                                   sleep 25
run candidat microservices/candidat ./mvnw spring-boot:run
run job microservices/job ./mvnw spring-boot:run -Dspring-boot.run.profiles=h2; sleep 20
run canditature microservices/canditature ./mvnw spring-boot:run
run meeting microservices/meeting sh -c "[ -d node_modules ] || npm install; npm start"
run notification microservices/notification sh -c "[ -d .venv ] || python3 -m venv .venv; . .venv/bin/activate; pip install -r requirements.txt; uvicorn app.main:app --port 8084"
sleep 20
run gateway apigateway ./mvnw spring-boot:run
echo "Eureka: http://localhost:8761   Gateway: http://localhost:8080"
