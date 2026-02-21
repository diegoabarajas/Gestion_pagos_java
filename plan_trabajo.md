# Plan de trabajo – Proyecto Gestión de Pagos (Java Spring Boot)

Este documento define el plan para completar el microservicio de **Gestión de Pagos** siguiendo la guía práctica de Docker y los requerimientos técnicos del proyecto. El resultado debe ser una API backend funcional, con PostgreSQL, Docker, Git y listada para subir al repositorio remoto indicado.

---

## Criterios obligatorios (tener en cuenta)

Los siguientes puntos deben aplicarse en todo el proyecto y en la ejecución del plan:

1. **Arquitectura:** Combinar **arquitectura por capas** y **arquitectura hexagonal**. Es decir: capas (controller, service, repository) más dominio en el centro, puertos (interfaces de entrada/salida) y adaptadores (REST, persistencia), de modo que la lógica de negocio no dependa del framework ni de la base de datos.
2. **Flujo de trabajo por fases:**  
   - Completar **una sola fase** a la vez.  
   - Al terminar la fase, **guardar versión** (commit y, si se desea, tag en Git).  
   - **No** ejecutar todas las fases seguidas: después de cada fase se pregunta si se continúa; solo cuando el responsable indique que seguir, se pasa a la siguiente.  
   - En el checklist final se marca con **X** cada ítem conforme se va completando.
3. **Calidad de código:**  
   - **Sin emojis** en código, commits ni documentación técnica.  
   - Principios **SOLID** aplicados en el diseño.  
   - **Código limpio** (nombres claros, métodos cortos, responsabilidad única, etc.).  
   - **Documentación dentro del código** suficiente para que cualquier persona entienda qué hace cada clase, método y decisión relevante (JavaDoc/comentarios donde aporten valor).

---

## Resumen del alcance

| Elemento | Descripción |
|----------|-------------|
| **Stack** | Java 17+, Spring Boot, PostgreSQL, Docker, Git |
| **Repositorio remoto** | https://github.com/diegoabarajas/Gestion_pagos.git |
| **Rama principal** | `principal` |
| **Entregables** | API REST, schema SQL, Dockerfile, docker-compose.yml, pruebas unitarias, documentación de ejecución |
| **Arquitectura** | Por capas + hexagonal (puertos y adaptadores) |
| **Flujo** | Una fase por iteración; versión guardada por fase; continuar solo cuando se indique |

---

## PARTE 1: Adecuación y versiones de herramientas

### 1.1 Versiones recomendadas (alineadas con la guía Docker)

| Herramienta | Versión | Notas |
|-------------|---------|--------|
| **Java** | 17 (LTS) | Eclipse Temurin 17; no instalar en el host, solo en contenedor. |
| **Spring Boot** | 3.2.x o 3.3.x | Compatible con Java 17. |
| **Maven** | 3.9.x | Para build dentro del contenedor. |
| **PostgreSQL** | 15 o 16 | Imagen oficial en Docker. |
| **Docker** | 20.10+ / Docker Compose V2 | `docker compose` (con espacio). |
| **Git** | 2.x | Para control de versiones y push a GitHub. |

### 1.2 Reglas de trabajo (según guía)

- No instalar Java ni Maven en el sistema; todo corre en Docker.
- Un proyecto = un `docker-compose.yml` en la raíz.
- Puertos documentados: aplicación `8080`, PostgreSQL `5432`.
- Variables sensibles (API Key, contraseñas) solo por variables de entorno; nunca en código.
- `.env` no se versiona; `.env.example` sí (template).

### 1.3 Repositorio Git

- **Remoto:** `https://github.com/diegoabarajas/Gestion_pagos.git`
- **Rama:** `principal` (renombrar con `git branch -M principal` si se parte de `main`).
- **Versionar:** código fuente, `docker/`, `docker-compose.yml`, `pom.xml`, `schema.sql`, `.gitignore`, `.dockerignore`, `README.md`, `.env.example`.
- **No versionar:** `.env`, `target/`, archivos de IDE, logs.

---

## PARTE 2: Estructura de ficheros y carpetas (capas + hexagonal)

### 2.1 Combinación capas + hexagonal

- **Dominio (hexagonal):** entidades de dominio y reglas de negocio puras; sin dependencias de frameworks ni de infraestructura.
- **Puertos (hexagonal):** interfaces que definen casos de uso (puertos de entrada) y persistencia (puertos de salida). El dominio y la aplicación dependen solo de estas interfaces.
- **Adaptadores (hexagonal) + capas:**  
  - **Entrada:** controladores REST (adaptadores que implementan o llaman a los puertos de entrada).  
  - **Salida:** implementaciones de repositorios (adaptadores que implementan los puertos de salida y usan JPA/BD).
- **Capa de aplicación (servicios):** orquestan casos de uso y usan los puertos; no conocen HTTP ni detalles de persistencia.

Con ello se respeta separación de responsabilidades (SOLID) y se facilita testing y mantenimiento.

### 2.2 Estructura objetivo del proyecto

```
Gestion_pagos/
├── docker/
│   └── java/
│       └── Dockerfile
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/gestionpagos/
│       │       ├── GestionPagosApplication.java
│       │       ├── config/
│       │       │   └── ApiKeyConfig.java (o filter/interceptor)
│       │       ├── domain/                      # Hexagonal: dominio puro
│       │       │   ├── Payment.java             # Entidad de dominio
│       │       │   └── (reglas de negocio si aplica)
│       │       ├── application/                 # Hexagonal: puertos de entrada/salida y casos de uso
│       │       │   ├── port/
│       │       │   │   ├── in/
│       │       │   │   │   └── PaymentUseCase.java   # Puerto de entrada (interfaz)
│       │       │   │   └── out/
│       │       │   │       └── PaymentRepositoryPort.java  # Puerto de salida (interfaz)
│       │       │   └── service/
│       │       │       └── PaymentService.java  # Caso de uso (implementa/usa puertos)
│       │       ├── adapter/
│       │       │   ├── in/
│       │       │   │   └── rest/
│       │       │   │       ├── PaymentController.java
│       │       │   │       └── dto/
│       │       │   │           ├── PaymentRequest.java
│       │       │   │           └── PaymentResponse.java
│       │       │   └── out/
│       │       │       └── persistence/
│       │       │           ├── PaymentJpaEntity.java   # Entidad JPA (adaptador)
│       │       │           └── PaymentJpaAdapter.java # Implementa PaymentRepositoryPort
│       │       ├── exception/
│       │       │   ├── GlobalExceptionHandler.java
│       │       │   ├── DuplicatePaymentException.java
│       │       │   └── ResourceNotFoundException.java
│       │       └── (mapper domain <-> DTO/JPA si se usa)
│       └── resources/
│           ├── application.properties
│           ├── application-docker.properties (opcional)
│           └── schema.sql (opcional aquí; se puede entregar en raíz)
│   └── test/
│       └── java/
│           └── com/example/gestionpagos/
│               ├── application/service/
│               │   └── PaymentServiceTest.java      # Pruebas del caso de uso con mocks
│               ├── adapter/in/rest/
│               │   └── PaymentControllerTest.java  # Pruebas del controlador (MockMvc)
│               └── (otras pruebas: validación, excepciones, etc.)
├── schema.sql                    # Entregable: tabla + restricciones + consultas + índices
├── docker-compose.yml
├── .dockerignore
├── .gitignore
├── .env.example
├── pom.xml
├── Makefile                      # Opcional: start, stop, up, down, logs
├── README.md                     # Instrucciones de ejecución
├── requerimientos.md
└── plan_trabajo.md
```

### 2.3 Ficheros clave y responsabilidad

| Fichero / paquete | Responsabilidad |
|-------------------|-----------------|
| `domain/` | Entidades y reglas de negocio; sin dependencias externas (hexagonal). |
| `application/port/in/` | Interfaces de casos de uso (puertos de entrada). |
| `application/port/out/` | Interfaces de persistencia (puertos de salida). |
| `application/service/` | Implementación de casos de uso; usa puertos in/out (capas + hexagonal). |
| `adapter/in/rest/` | Controladores y DTOs; adaptador HTTP que llama a los puertos de entrada. |
| `adapter/out/persistence/` | Entidad JPA y adaptador que implementa el puerto de salida; capa repository. |
| `docker/java/Dockerfile` | Imagen Java 17 + Maven; build multi-etapa; JRE para ejecución. |
| `docker-compose.yml` | Servicios `app` y `db` (PostgreSQL); variables de entorno; healthcheck. |
| `pom.xml` | Java 17, Spring Boot, JPA, Validation, PostgreSQL, etc. |
| `application.properties` | Perfiles, datasource, logging controlado. |
| `schema.sql` | DDL tabla `payments`, constraint de unicidad, consultas e índices justificados. |
| `.env.example` | Template: `API_KEY`, `SPRING_DATASOURCE_*`, etc. |
| `.dockerignore` | Excluir `target/`, `.git`, `.env`, etc. |
| `src/test/java/` | Pruebas unitarias: mismo paquete que las clases bajo test; JUnit 5, Mockito, MockMvc. |

### 2.4 Principios SOLID y documentación en código

- **S (Single Responsibility):** Cada clase con una única razón de cambio (ej.: controller solo HTTP, service solo orquestación, dominio solo reglas).
- **O (Open/Closed):** Extender por nuevas implementaciones de puertos (adaptadores) sin modificar el dominio ni los casos de uso.
- **L (Liskov):** Las implementaciones de puertos (adaptadores) sustituibles sin romper contratos.
- **I (Interface Segregation):** Puertos pequeños y específicos (por ejemplo, solo lo necesario para pagos).
- **D (Dependency Inversion):** La aplicación depende de interfaces (puertos), no de implementaciones concretas; Spring inyecta los adaptadores.
- **Documentación:** JavaDoc en clases públicas e interfaces; comentarios breves donde la intención no sea obvia; sin emojis.

---

## PARTE 3: Dependencias (librerías) Maven

### 3.1 Dependencias mínimas en `pom.xml`

- **spring-boot-starter-web** – REST API.
- **spring-boot-starter-data-jpa** – Capa de persistencia y repositorios.
- **spring-boot-starter-validation** – Validación de DTOs (`@Valid`, `@NotNull`, etc.).
- **postgresql** – Driver JDBC para PostgreSQL.
- **spring-boot-starter-actuator** (opcional) – Para exponer `/health` de forma estándar; si no, un `@RestController` con `GET /health` es suficiente.
- **spring-boot-starter-test** – Incluye JUnit 5, Mockito, AssertJ y MockMvc; necesario para pruebas unitarias e integración de controladores.

No incluir librerías innecesarias; mantener el proyecto mínimo y claro.

---

## PARTE 4: Plan de implementación paso a paso

**Regla de ejecución:** se trabaja **una fase cada vez**. Al finalizar una fase:
1. Guardar versión en Git (commit con mensaje descriptivo; opcionalmente tag, por ejemplo `fase-0`, `fase-1`, etc.).
2. Marcar en el **Checklist final** (PARTE 5) con **X** los ítems completados.
3. Detenerse y **preguntar si se continúa** con la siguiente fase.
4. Solo cuando el responsable indique que seguir, se pasa a la siguiente fase. No se ejecutan todas las fases de corrido.

---

### Fase 0: Preparación del entorno y repositorio

1. Crear carpeta del proyecto (si no existe) y ubicarse en ella.
2. Inicializar Git: `git init`.
3. Añadir remoto: `git remote add origin https://github.com/diegoabarajas/Gestion_pagos.git`.
4. Verificar que Docker y Docker Compose estén instalados (`docker --version`, `docker compose version`).
5. Al terminar: commit (y opcional tag `fase-0`), marcar ítems del checklist, preguntar si continuar.

---

### Fase 1: Proyecto base Spring Boot y estructura (capas + hexagonal)

1. **Generar proyecto Spring Boot (Java 17, Maven)**  
   Opción A: Desde la máquina con Docker (sin instalar Java), usar Spring Initializr por línea de comandos o descargar desde https://start.spring.io y descomprimir en la raíz del proyecto.  
   Opción B: Crear a mano la estructura de carpetas y un `pom.xml` con parent `spring-boot-starter-parent`, Java 17, y las dependencias: `web`, `data-jpa`, `validation`, `postgresql`.

2. **Definir coordenadas Maven:** por ejemplo `groupId: com.example`, `artifactId: gestion-pagos`, `name: GestionPagos`.

3. **Crear la clase principal:** `GestionPagosApplication.java` con `@SpringBootApplication`.

4. **Estructura capas + hexagonal:** crear paquetes según PARTE 2.2: `domain`, `application/port/in`, `application/port/out`, `application/service`, `adapter/in/rest`, `adapter/out/persistence`, `config`, `exception`.
5. Al terminar: commit (y opcional tag `fase-1`), marcar ítems del checklist, preguntar si continuar.

---

### Fase 2: Modelo de datos y persistencia (dominio, puerto de salida, adaptador)

1. **Dominio:** entidad de dominio `Payment` (o modelo de dominio) con `id`, `numeroCredito`, `valor`, `fecha`; sin anotaciones JPA. Reglas de negocio (valor > 0, etc.) pueden vivir en dominio o en caso de uso.

2. **Puerto de salida:** interfaz `PaymentRepositoryPort` en `application/port/out` con métodos necesarios (guardar, buscar por numeroCredito ordenado por fecha, existe por idempotencia, etc.). Sin referencias a JPA.

3. **Adaptador de persistencia:** `PaymentJpaEntity` (entidad JPA con tabla `payments`) y `PaymentJpaAdapter` que implemente `PaymentRepositoryPort` usando un `JpaRepository` interno o acceso a BD. Constraint único para idempotencia: `(numero_credito, fecha, valor)`.

4. **`schema.sql` (entregable):**  
   - Crear tabla `payments` con tipos acordes (VARCHAR, NUMERIC/DECIMAL, DATE).  
   - Constraint UNIQUE o índice único sobre `(numero_credito, fecha, valor)`.  
   - Consulta: total pagado por `numero_credito`.  
   - Consulta: top 5 créditos con mayor pago en un rango de fechas.  
   - Índices y justificación breve en comentarios en el archivo o en README.

5. **Configuración de datasource:** en `application.properties` (o `application-docker.properties`) usar placeholders desde variables de entorno: `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`; y `spring.jpa.hibernate.ddl-auto` según estrategia (validate/none si se aplica schema.sql, o update en desarrollo).
6. Al terminar: commit (y opcional tag `fase-2`), marcar ítems del checklist, preguntar si continuar.

---

### Fase 3: API REST (puerto de entrada, caso de uso, adaptador REST)

1. **Puerto de entrada:** interfaz `PaymentUseCase` (o similar) en `application/port/in` con métodos: registrar pago (recibe modelo de dominio o DTO de aplicación), listar por numeroCredito. La implementación vivirá en `application/service`.

2. **Caso de uso:** `PaymentService` implementa `PaymentUseCase`, usa `PaymentRepositoryPort` (inyección), aplica idempotencia y lanza excepciones de dominio (DuplicatePaymentException, ResourceNotFoundException) para que el adaptador REST las traduzca a HTTP.

3. **POST /payments** (adaptador REST):  
   - Body: DTO con `numeroCredito`, `valor`, `fecha`.  
   - Validaciones en DTO: `valor > 0`, `numeroCredito` obligatorio (`@NotNull`, `@Positive`, etc.).  
   - Controller llama al puerto de entrada (PaymentUseCase). Idempotencia en servicio: mismo `numeroCredito` + `fecha` + `valor` → **409 Conflict**. Validación fallida → **400**. Error no controlado → **500**.  
   - Respuesta exitosa: **201 Created** y cuerpo con el pago creado.

4. **GET /payments/{numeroCredito}:**  
   - Devolver lista de pagos del crédito, ordenados por fecha.  
   - Si no hay pagos para ese crédito → **404 Not Found**.

5. **GET /health:**  
   - Responder con cuerpo simple: `OK` (text/plain o JSON `{"status":"OK"}`).  
   - No protegido por API Key.
6. Código documentado (JavaDoc/comentarios), sin emojis; nombres claros (código limpio).
7. Al terminar: commit (y opcional tag `fase-3`), marcar ítems del checklist, preguntar si continuar.

---

### Fase 4: Manejo global de excepciones y logs

1. **GlobalExceptionHandler** (`@RestControllerAdvice`):  
   - Capturar excepciones de validación (MethodArgumentNotValidException) → 400.  
   - DuplicatePaymentException → 409.  
   - ResourceNotFoundException (o equivalente) → 404.  
   - Genérica → 500.  
   - Respuestas con cuerpo JSON estructurado (mensaje, código) sin exponer stack traces.

2. **Logging:**  
   - Configurar nivel y formato en `application.properties`.  
   - En producción/Docker no loguear stack traces completos al cliente; solo en logs del servidor con nivel adecuado (por ejemplo ERROR en servidor, sin enviar stack en respuesta HTTP).

3. Documentar en código el propósito del handler y de cada mapeo de excepción; sin emojis.
4. Al terminar: commit (y opcional tag `fase-4`), marcar ítems del checklist, preguntar si continuar.

---

### Fase 5: Pruebas unitarias

1. **Herramientas:** JUnit 5, Mockito y AssertJ (incluidos en `spring-boot-starter-test`). Opcional: MockMvc para tests de controladores sin levantar el contexto completo o con `@WebMvcTest`.

2. **Qué probar (caso de uso – PaymentService):**  
   - Registrar pago válido: retorna el pago creado y se invoca al puerto de salida (mock).  
   - Idempotencia: mismo numeroCredito + fecha + valor lanza o retorna DuplicatePaymentException (o equivalente).  
   - Validaciones de negocio: valor menor o igual a 0, numeroCredito nulo o vacío (según dónde se validen).  
   - Listar por numeroCredito: retorna lista ordenada por fecha; si no hay datos, lanza ResourceNotFoundException (o se retorna vacío según requisito).  
   - Usar mocks del `PaymentRepositoryPort`; no usar base de datos real en estas pruebas.

3. **Qué probar (adaptador REST – PaymentController):**  
   - POST /payments con body válido y API Key: 201 y cuerpo coherente.  
   - POST /payments sin API Key o con API Key inválida: 401.  
   - POST /payments con body inválido (valor 0, campos faltantes): 400.  
   - POST /payments duplicado (idempotencia): 409.  
   - GET /payments/{numeroCredito} con datos: 200 y lista ordenada por fecha.  
   - GET /payments/{numeroCredito} sin datos: 404.  
   - GET /health: 200 y cuerpo "OK" (sin exigir API Key).  
   - Puede usarse MockMvc con el use case mockeado o con contexto parcial `@WebMvcTest` para no levantar BD.

4. **Otras pruebas (opcional pero recomendado):**  
   - GlobalExceptionHandler: que cada tipo de excepción se traduzca al código HTTP correcto (400, 404, 409, 500).  
   - DTOs o validaciones: que las anotaciones de validación se apliquen correctamente (tests de integración con `@Valid` o tests unitarios del mapper/validator).

5. **Convenciones:**  
   - Nombres descriptivos (given/when/then o arrange/act/assert); un comportamiento por test cuando sea posible.  
   - Documentar con comentarios o JavaDoc el propósito de cada test si no es obvio; sin emojis.  
   - Tests rápidos y sin dependencias externas (no BD ni HTTP real en unit tests).

6. **Ejecución:**  
   - En desarrollo: `mvn test` (o desde IDE).  
   - En Dockerfile: decidir si se ejecutan tests en el build (`mvn package`, que incluye `test`) o se omite con `-DskipTests` para builds más rápidos; documentar la decisión en README.

7. Al terminar: commit (y opcional tag `fase-5`), marcar ítems del checklist, preguntar si continuar.

---

### Fase 6: Seguridad con API Key

1. **Variable de entorno:** por ejemplo `API_KEY`; valor obligatorio en Docker vía `docker-compose.yml` (o `.env`).

2. **Protección de endpoints:**  
   - Interceptor, Filter o componente de Spring que lea el header `X-API-KEY` y lo compare con el valor de la variable de entorno.  
   - Excluir explícitamente `GET /health` de esta comprobación.

3. **Respuesta 401:** si el header falta o el valor no coincide, devolver **401 Unauthorized** con mensaje genérico (sin revelar el valor correcto).

4. **No hardcodear:** el valor solo en variable de entorno (y en `.env.example` como ejemplo, sin valor real).
5. Al terminar: commit (y opcional tag `fase-6`), marcar ítems del checklist, preguntar si continuar.

---

### Fase 7: Docker

1. **Dockerfile (multi-etapa):**  
   - Etapa build: imagen `maven:3.9-eclipse-temurin-17`, copiar `pom.xml`, `mvn dependency:go-offline`, copiar código, `mvn package -DskipTests`.  
   - Etapa run: imagen `eclipse-temurin:17-jre`, copiar el JAR generado, `EXPOSE 8080`, `ENTRYPOINT` con `java -jar`.  
   - Ubicación sugerida: `docker/java/Dockerfile`.

2. **docker-compose.yml:**  
   - Servicio `app`: build con `context: .`, `dockerfile: docker/java/Dockerfile`; puerto `8080:8080`; variables de entorno: `SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/gestion_pagos`, usuario/contraseña, `API_KEY`, y si aplica `SPRING_JPA_HIBERNATE_DDL_AUTO`.  
   - Servicio `db`: imagen `postgres:15` o `postgres:16`; variables `POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_DB`; volumen para persistencia; puerto `5432:5432`; healthcheck con `pg_isready`.  
   - `app` con `depends_on: db` (condition: service_healthy si se usa healthcheck).

3. **.dockerignore:**  
   Incluir: `target/`, `.git`, `.env`, `*.md` (opcional), `.idea`, `*.iml`, para que el build sea rápido y seguro.

4. **Verificación:** ejecutar `docker compose up --build` y comprobar que la API responde en `http://localhost:8080` y que `/health` devuelve OK; probar POST y GET con y sin API Key.
5. Al terminar: commit (y opcional tag `fase-7`), marcar ítems del checklist, preguntar si continuar.

---

### Fase 8: Makefile (opcional pero recomendado)

1. Definir objetivos: `up`, `down`, `start`, `stop`, `logs`, `shell` (entrar al contenedor de la app).  
2. Documentar en README que el flujo diario puede ser `make stop` al final del día y `make start` al iniciar, sin borrar volúmenes.
3. Al terminar: commit (y opcional tag `fase-8`), marcar ítems del checklist, preguntar si continuar.

---

### Fase 9: Documentación y Git

1. **README.md:**  
   - Requisitos (Docker, Docker Compose).  
   - Cómo ejecutar: `docker compose up` (y opcionalmente `make up`).  
   - Cómo ejecutar pruebas unitarias: `mvn test` (o desde contenedor si aplica).  
   - Cómo probar la API: ejemplo de `curl` para POST con API Key y para GET; mención de `/health`.  
   - Variables de entorno necesarias (listar las de `.env.example`).

2. **.env.example:**  
   Ejemplo con `API_KEY=your-api-key`, `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, sin valores reales.

3. **.gitignore:**  
   Incluir: `target/`, `.env`, `.idea`, `*.iml`, `*.log`, etc.

4. **Commit y push:**  
   - `git add .` (respetando .gitignore).  
   - `git commit -m "Documentación y configuración final"`.  
   - `git branch -M principal` (si aún no está en `principal`).  
   - `git push -u origin principal`.
5. Marcar todos los ítems restantes del checklist con X. No usar emojis en mensajes de commit ni en README.

---

## PARTE 5: Checklist final antes de entrega

Marcar con **X** cada ítem cuando se complete (por ejemplo `[X]`). Se va completando fase a fase; no es necesario terminar todo en una sola pasada.

- [X] Java 17 y Spring Boot configurados en `pom.xml`.
- [X] Arquitectura por capas más hexagonal: dominio, puertos (in/out), adaptadores (REST, persistencia), servicios de aplicación.
- [X] POST /payments con validación, idempotencia y códigos 400, 409, 500.
- [X] GET /payments/{numeroCredito} con orden por fecha y 404 si no hay datos.
- [X] GET /health responde OK y no está protegido por API Key.
- [X] Manejo global de excepciones y logs controlados (sin exponer stack al cliente).
- [X] Pruebas unitarias: caso de uso (PaymentService) con mocks del puerto de salida; controlador (PaymentController) con MockMvc; cubrir validaciones, idempotencia (409), 404, 401, 201, 200 en /health; tests documentados y ejecutables con `mvn test`.
- [X] API Key en header X-API-KEY, configurada por variable de entorno; 401 si falta o es inválida.
- [X] PostgreSQL como única BD; `schema.sql` con tabla, constraint de duplicados, consultas e índices justificados.
- [X] Dockerfile y docker-compose.yml que levantan app + PostgreSQL.
- [X] `docker compose up` ejecuta correctamente la aplicación.
- [X] README con instrucciones claras de ejecución y uso (sin emojis).
- [ ] Repositorio con remoto y rama `principal` configurados y código subido.
- [X] Principios SOLID aplicados; código limpio; documentación en código (JavaDoc/comentarios) para que cualquiera entienda el código; sin emojis en código ni documentación técnica.
- [X] Versión guardada por cada fase completada (commit; opcionalmente tag).

---

## Orden sugerido de ejecución (resumen)

1. Fase 0: Git y remoto. Guardar versión; marcar checklist; preguntar si continuar.  
2. Fase 1: Proyecto Spring Boot y estructura capas + hexagonal (paquetes domain, application/port, application/service, adapter). Guardar versión; marcar checklist; preguntar si continuar.  
3. Fase 2: Dominio, puerto de salida, adaptador de persistencia, schema.sql, configuración BD. Guardar versión; marcar checklist; preguntar si continuar.  
4. Fase 3: Puerto de entrada, caso de uso, adaptador REST (POST/GET /payments, GET /health). Guardar versión; marcar checklist; preguntar si continuar.  
5. Fase 4: GlobalExceptionHandler y logging. Guardar versión; marcar checklist; preguntar si continuar.  
6. Fase 5: Pruebas unitarias (PaymentService con mocks, PaymentController con MockMvc; validaciones, idempotencia, códigos HTTP). Guardar versión; marcar checklist; preguntar si continuar.  
7. Fase 6: Filtro/interceptor de API Key. Guardar versión; marcar checklist; preguntar si continuar.  
8. Fase 7: Dockerfile y docker-compose con PostgreSQL. Guardar versión; marcar checklist; preguntar si continuar.  
9. Fase 8: Makefile (opcional). Guardar versión; marcar checklist; preguntar si continuar.  
10. Fase 9: README, .env.example, .gitignore y push a `principal`. Marcar ítems restantes del checklist con X.

En todo el código: SOLID, código limpio, documentación clara en código, sin emojis.

Con este plan se cubren la guía de Docker, los requisitos técnicos, la sección "tener en cuenta" de `requerimientos.md`, las pruebas unitarias y la entrega en el repositorio indicado con la rama `principal`.