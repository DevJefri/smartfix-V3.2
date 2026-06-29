# Smartfix

Sistema de gestion de reparaciones tecnicas construido con una arquitectura de microservicios en Spring Boot. Permite registrar clientes, administrar el ciclo de vida de una reparacion y autenticar usuarios mediante JWT, todo orquestado a traves de un BFF (Backend For Frontend).

---

## Tabla de contenidos

- [Arquitectura general](#arquitectura-general)
- [C1 — Microservicios base](#c1--microservicios-base)
- [C2 — BFF, seguridad y testing](#c2--bff-seguridad-y-testing)
- [Modulos del proyecto](#modulos-del-proyecto)
- [Stack tecnologico](#stack-tecnologico)
- [Como ejecutar el proyecto](#como-ejecutar-el-proyecto)
- [Documentacion interactiva (Swagger)](#documentacion-interactiva-swagger)
- [Testing](#testing)
- [Seguridad](#seguridad)
- [Estructura de carpetas](#estructura-de-carpetas)

---

## Arquitectura general

Smartfix esta dividido en tres servicios independientes, cada uno con responsabilidad unica:

| Servicio | Puerto | Responsabilidad |
|---|---|---|
| `ms-cliente` | 8081 | Autenticacion de usuarios y CRUD de clientes |
| `ms-reparacion` | 8082 | CRUD de reparaciones y su ciclo de estado |
| `bff-web` | 8083 | Orquesta ambos microservicios para el frontend |

El proyecto se desarrollo en dos etapas — **C1** y **C2** — que se documentan por separado a continuacion.

---

## C1 — Microservicios base

Primera etapa del proyecto: construccion de los dos microservicios principales, cada uno con su propia base de datos PostgreSQL, sin conocerse entre si salvo por una llamada HTTP puntual.

![Diagrama C1 - Microservicios base](docs/c1_diagram.png)

**Flujo representado:**

1. Un cliente HTTP (Postman o el frontend) envia `POST /api/reparaciones` a `ms-reparacion`.
2. `ReparacionController` delega en `ReparacionServiceImpl`.
3. El service llama a `ClienteVerificacionService`, que consulta a `ms-cliente` (`GET /api/customers/{rut}`) para confirmar que el cliente existe antes de continuar.
4. Si el cliente existe, se guarda la reparacion en la base de datos de `ms-reparacion` con estado inicial `RECIBIDO`.

**Resultado de esta etapa:**
- Dos microservicios funcionando de forma independiente.
- Autenticacion con JWT en `ms-cliente` (registro y login).
- CRUD completo de clientes y de reparaciones.
- Comunicacion HTTP basica entre microservicios.

---

## C2 — BFF, seguridad y testing

Segunda etapa: se agrega el `bff-web`, que orquesta ambos microservicios para que el frontend haga una sola llamada en vez de hablar con cada servicio por separado. Tambien se refuerza la seguridad de las llamadas internas y se agregan pruebas automatizadas.

![Diagrama C2 - BFF, seguridad y orquestacion](docs/c2_diagram.png)

**Flujo representado:**

1. El frontend hace una unica llamada: `GET /bff/dashboard/{rut}`.
2. `DashboardController` delega en `BffServiceImpl`.
3. El BFF llama **en paralelo** (`Mono.zip()`) a `ms-cliente` y `ms-reparacion`, usando `WebClient` reactivo.
4. Internamente, cuando `ms-reparacion` necesita verificar un cliente, genera un **token JWT interno de 60 segundos** (rol `INTERNAL_SERVICE`) y lo envia a `ms-cliente`, en vez de depender de una ruta publica sin autenticacion.
5. El BFF combina ambas respuestas en un solo JSON (`DashboardResponseDTO`) y se lo entrega al frontend.

**Resultado de esta etapa:**
- `bff-web` operativo, reduciendo la complejidad del frontend.
- Comunicacion interna entre microservicios autenticada (sin rutas publicas inseguras).
- 8 pruebas automatizadas (unitarias de service y controller, mas integracion con H2).
- Documentacion interactiva con Swagger en los tres modulos.

---

## Modulos del proyecto

### ms-cliente (puerto 8081)
- `POST /api/auth/register` y `/api/auth/login` — autenticacion, publico.
- `GET /POST /PUT /DELETE /api/customers` — CRUD de clientes, protegido con JWT.
- Validaciones con Bean Validation (RUT, email, telefono).
- Persistencia con Spring Data JPA + Flyway sobre PostgreSQL.

### ms-reparacion (puerto 8082)
- `POST /api/reparaciones` — crea una reparacion, verificando antes que el cliente exista.
- `GET /api/reparaciones` y `/cliente/{rut}` — listados.
- `PATCH /api/reparaciones/{id}/estado` — cambia el estado (`RECIBIDO`, `EN_PROCESO`, `LISTO`).
- Se comunica con `ms-cliente` usando un token JWT interno generado en tiempo de ejecucion.

### bff-web (puerto 8083)
- `POST /bff/auth/login` — login unificado para el frontend.
- `GET /bff/dashboard/{rut}` — combina datos de cliente y sus reparaciones en una sola respuesta.
- Usa `WebClient` (WebFlux) para llamadas reactivas y en paralelo a los microservicios.
- Maneja errores de forma centralizada con `GlobalBffExceptionHandler`.

---

## Stack tecnologico

- **Lenguaje:** Java 25
- **Framework:** Spring Boot 4.1.0
- **Seguridad:** Spring Security + JWT (`io.jsonwebtoken`)
- **Persistencia:** Spring Data JPA + PostgreSQL + Flyway
- **Documentacion:** springdoc-openapi (Swagger UI)
- **Testing:** JUnit 5, Mockito, H2 (en memoria), JaCoCo (cobertura)
- **Comunicacion entre servicios:** WebClient (bff-web) y RestTemplate (ms-reparacion -> ms-cliente)
- **Contenedores:** Docker y Docker Compose

---

## Como ejecutar el proyecto

### Requisitos
- Docker y Docker Compose instalados.

### Pasos

```bash
# 1. Clonar o descomprimir el proyecto
cd Smartfix

# 2. Levantar todos los servicios (build incluido)
docker-compose up --build
```

Si la primera build falla por timeout descargando Gradle, simplemente repite el comando — la segunda vez usa cache y es mucho mas rapido.

### Servicios disponibles una vez levantado

| Servicio | URL base |
|---|---|
| ms-cliente | http://localhost:8081 |
| ms-reparacion | http://localhost:8082 |
| bff-web | http://localhost:8083 |

### Flujo de prueba sugerido

1. `POST http://localhost:8081/api/auth/register` — crear un usuario y obtener un token JWT.
2. Usar ese token (`Authorization: Bearer <token>`) para crear un cliente en `POST /api/customers`.
3. Crear una reparacion en `POST http://localhost:8082/api/reparaciones`, referenciando el RUT del cliente creado.
4. Consultar el dashboard combinado en `GET http://localhost:8083/bff/dashboard/{rut}`.

---

## Documentacion interactiva (Swagger)

Cada modulo expone su propia documentacion OpenAPI:

```
ms-cliente:    http://localhost:8081/swagger-ui.html
ms-reparacion: http://localhost:8082/swagger-ui.html
bff-web:       http://localhost:8083/swagger-ui.html
```

Usa el boton **Authorize** en la esquina superior derecha para pegar tu token JWT y probar los endpoints protegidos directamente desde el navegador.

---

## Testing

El proyecto cuenta con **8 pruebas automatizadas** repartidas entre `ms-cliente` y `ms-reparacion`:

| Tipo | Cantidad | Descripcion |
|---|---|---|
| Unit test — Service | 5 | Reglas de negocio con Mockito (creacion, conflictos, errores 404) |
| Unit test — Controller | 2 | Verifica que el controller devuelva los `ResponseEntity` correctos |
| Integracion — Repository | 1 | Consultas JPA reales contra una base de datos H2 en memoria |

### Ejecutar los tests

```bash
cd ms-cliente
./gradlew test

cd ../ms-reparacion
./gradlew test
```

### Ver el reporte de cobertura (JaCoCo)

```bash
./gradlew test jacocoTestReport
```

El reporte HTML queda en `build/reports/jacoco/test/html/index.html`.

---

## Seguridad

- Autenticacion basada en **JWT** (`HS256`), emitido por `ms-cliente` al hacer login o registro.
- Cada microservicio valida el token de forma independiente mediante un filtro propio (`JwtFilter`).
- Las rutas de autenticacion (`/api/auth/**`) y de documentacion (`/swagger-ui/**`, `/v3/api-docs/**`) son las unicas publicas; todo lo demas requiere token.
- **Comunicacion interna autenticada:** `ms-reparacion` no depende de rutas publicas para consultar a `ms-cliente`. En su lugar, genera un token JWT propio de corta duracion (60 segundos, rol `INTERNAL_SERVICE`) firmado con el mismo secreto compartido, simulando una llamada autenticada real.

---

## Estructura de carpetas

```
Smartfix/
├── docker-compose.yml
├── docs/
│   ├── c1_diagram.png
│   └── c2_diagram.png
├── ms-cliente/
│   └── src/main/java/cl/ms_cliente/
│       ├── controller/
│       ├── service/
│       ├── repository/
│       ├── security/
│       ├── model/
│       ├── dto/
│       └── exception/
├── ms-reparacion/
│   └── src/main/java/cl/ms_reparacion/
│       ├── controller/
│       ├── service/
│       ├── repository/
│       ├── security/
│       ├── model/
│       ├── dto/
│       └── exception/
└── bff/
    └── src/main/java/cl/bff_web/
        ├── controller/
        ├── service/
        ├── client/
        ├── security/
        ├── config/
        ├── dto/
        └── exception/
```
