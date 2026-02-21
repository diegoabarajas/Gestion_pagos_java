# Gestion de Pagos

Microservicio REST para gestion de pagos. Java 17, Spring Boot, PostgreSQL. Arquitectura por capas y hexagonal.

## Requisitos

- Docker y Docker Compose (V2)
- Opcional: Maven 3.9+ y Java 17 para ejecutar pruebas en local

## Ejecutar con Docker

```bash
docker compose up -d --build
```

O usando el Makefile:

```bash
make up
```

La API queda en `http://localhost:8080`. PostgreSQL en el puerto 5432.

Para detener sin borrar datos (recomendado al final del dia):

```bash
make stop
```

Para arrancar de nuevo:

```bash
make start
```

Para detener y eliminar contenedores (los volúmenes de la BD se conservan):

```bash
make down
```

Otros comandos: `make logs` (ver logs), `make shell` (entrar al contenedor de la app).

## Variables de entorno

Ver `.env.example`. Las principales:

- `API_KEY`: valor que debe enviarse en el header `X-API-KEY` para los endpoints protegidos.
- En Docker el compose define por defecto `API_KEY=changeme` si no se pasa otra.

Para ejecucion local o sobreescribir en Docker, copia `.env.example` a `.env` y ajusta los valores (no versionar `.env`).

## Probar la API

Los endpoints `GET /` y `GET /health` son publicos. El resto requiere el header `X-API-KEY` con el valor configurado (por defecto en Docker: `changeme`).

Health (sin API Key):

```bash
curl http://localhost:8080/health
```

Registrar un pago:

```bash
curl -X POST http://localhost:8080/payments \
  -H "Content-Type: application/json" \
  -H "X-API-KEY: changeme" \
  -d '{"numeroCredito":"1234","valor":25000,"fecha":"2026-02-19"}'
```

Listar pagos de un credito:

```bash
curl -H "X-API-KEY: changeme" http://localhost:8080/payments/1234
```

Sin header o con clave incorrecta se responde 401.

## Pruebas unitarias

En local (con Maven instalado):

```bash
mvn test
```

Desde Docker (sin Maven en el host):

```bash
docker run --rm -v "$(pwd)":/app -w /app maven:3.9-eclipse-temurin-17 mvn test -B
```

Nota: en algunos entornos Docker los tests pueden fallar por limitaciones de Mockito (attach). Ejecutarlos en la maquina local o en CI suele ser mas fiable.

## Estructura

- `docker/java/Dockerfile`: build multi-etapa (Maven + JRE 17).
- `docker-compose.yml`: servicios app y PostgreSQL.
- `schema.sql`: DDL, restricciones, consultas de ejemplo e indices.
- Codigo en `src/main/java`: dominio, puertos, adaptadores (REST, persistencia), configuracion y excepciones.

## Licencia

Uso interno / prueba tecnica.
----------------------------------------------------------------------------------------------------------------------------
----------------------------------------------------------------------------------------------------------------------------
Solucion de preguntas:

Caso de Producción (Análisis Breve)
1. Si aparecen errores 500 intermitentes, ¿qué revisarías primero?
Revisar logs de la aplicacion para identificar el stacktrace y detectar patrones del error, Validar si el problema proviene de una excepcion no controolada, tome out o fallo de dependencias.
Anlizar metricas de cpu, memoria y uso del GC para descaratar saturacion o memoria leaks, revisar el estado del pool sobre las conexiones (HikariCP) para verificar si esta agotdo, confirmar disponiblilidad de servicios externos como API (Bancaria / financiera) o getway de pagos, por ultimo revisar posibles problemas de transacciones o bloqueos en bases de datos.

2. Si la base de datos responde lento, ¿qué pasos técnicos tomarías?
Revisar primero metricas de datos (CPU, memoria, IOPS y conexion activas). Analizar el slow query log para identificarconsultas problematicas.
Evalucion de planes de ejecucion para descarte de full table sacn, que consumen mas cpu y tiempo de respuesta, validacion de indices (malos diseños, index faltantes) transacciones largas o poco optimas. verificacion del pool de conexiones. Implemetacion de cache, escalamiento vertical/horizontal.

3. ¿Qué métricas básicas monitorearías en un sistema financiero?
Monitoreo de tasas de error (4xx/5xx) y excepciones criticas. Latencias promedio y percentiles p95/p99 en transacciones. observar transacciones por segundo. uso de CPU, memoria y comportamiento del GC. Estado de pool de conexiones y tiempos de respuesta de la DB. Locks, deadlock y tiempos de consulta.
Tiempos promedio de confirmacion de pagos y numeros de reintentos.
-----------------------------------------------------------------------------------------------------------------------------
-----------------------------------------------------------------------------------------------------------------------------
7. Uso de Herramientas de IA

Se utilizaron herramientas de IA como apoyo para aumentar la productividad durante el desarrollo. Se usaron para: mejora y limpieza del codigo respetando la logica y estructura base, documentacion (README, comentarios inline), manejo y resolucion de errores (p. ej. configuracion de tests en Docker), y para discutir y refinar la arquitectura y la estructura del proyecto. Tambien para redactar y mejorar el plan de trabajo y para contrastar el avance con ese plan y con los requerimientos. El codigo generado o sugerido se valido mediante pruebas unitarias (PaymentServiceTest, PaymentControllerTest) y ejecucion manual de la API.
