.PHONY: fetch-openapi build test check format clean fetch-features e2e e2e-run

fetch-openapi:
	bash scripts/fetch-openapi.sh

build:
	./gradlew build

test:
	./gradlew test

check:
	./gradlew check

format:
	./gradlew spotlessApply

clean:
	./gradlew clean

fetch-features:
	bash scripts/fetch-features.sh

e2e: fetch-features
	docker compose -f docker-compose.e2e.yml up -d --wait
	bash scripts/e2e-bootstrap.sh
	set -a && . .env.e2e && set +a && $(MAKE) e2e-run
	docker compose -f docker-compose.e2e.yml down -v

e2e-run:
	./gradlew e2eTest
