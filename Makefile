# Makefile para Gestion de Pagos (Docker)
# Uso: make up | down | start | stop | logs | shell

.PHONY: up down start stop logs shell show-urls

up:
	docker compose up -d --build
	@$(MAKE) show-urls

down:
	docker compose down

stop:
	docker compose stop
	@echo "Para arrancar de nuevo: make start"

start:
	docker compose start
	@$(MAKE) show-urls

logs:
	docker compose logs -f

shell:
	docker compose exec app sh

show-urls:
	@echo ""
	@echo "Acceso:"
	@echo "  API:     http://localhost:8080"
	@echo "  Health:  http://localhost:8080/health"
	@echo "  PostgreSQL: localhost:5432 (usuario postgres, BD gestion_pagos)"
	@echo ""
