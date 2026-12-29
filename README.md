# Mini Bank

Backend de un banco digital simulado construido con Java 27 + Spring Boot + PostgreSQL.

## Tech Stack

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 27 |
| Framework | Spring Boot 4 |
| Base de datos | PostgreSQL 16 |
| Seguridad | Spring Security + JWT |
| Validación | Jakarta Validation |
| ORM | Spring Data JPA / Hibernate |
| Contenedores | Docker + Docker Compose |

## Modelo de datos

```mermaid
erDiagram
    USUARIO {
        uuid id PK
        string nombre
        string apellido
        date fechaNacimiento
        string correo UK
        string contrasenaHash
        string fotoDocumento
    }
    CUENTA {
        uuid id PK
        uuid usuario_id FK
        string divisa "COP | USD | EUR"
        decimal saldo
    }
    TRANSACCION {
        uuid id PK
        uuid cuenta_origen_id FK "nullable en recargas"
        uuid cuenta_destino_id FK
        decimal montoOrigen "nullable en recargas"
        decimal montoDestino
        decimal tasaUsada
        string tipo "RECARGA | TRANSFERENCIA"
        string estado "PENDIENTE | COMPLETADA | RECHAZADA"
        timestamp fecha
    }
    TASA_CAMBIO {
        uuid id PK
        string divisaOrigen
        string divisaDestino
        decimal tasa
        timestamp fecha
    }

    USUARIO ||--o{ CUENTA : "tiene (1 por divisa)"
    CUENTA |o--o{ TRANSACCION : "origen (nullable)"
    CUENTA ||--o{ TRANSACCION : "destino"
```

## Funcionalidades

- Registro de usuario con foto de documento
- Autenticación con JWT (expira en 15 min)
- Cuentas automáticas en COP, USD y EUR al registrarse
- Recarga por PSE (simulado) — idempotente
- Transferencias entre cuentas con conversión de divisa
- Historial de transacciones paginado
- Autorización de cuentas de menores

## Requisitos previos

- [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- Java 27+
- Maven 3.9+

## Correr localmente

**1. Levantar PostgreSQL y pgAdmin:**

```bash
docker compose up -d
```

**2. Correr la aplicación:**

```bash
./mvnw spring-boot:run
```

La API queda en `http://localhost:8080`.

**pgAdmin** (interfaz visual de BD): `http://localhost:5050`
- Email: `admin@minibank.com`
- Password: `admin123`
- Servidor: host `postgres`, puerto `5432`, BD `minibank`, user `minibank`, password `minibank123`

## Estructura del proyecto

```
src/main/java/com/bank/mini_bank/
├── config/          # Configuración de seguridad, beans globales
├── controller/      # Endpoints REST
├── dto/             # Objetos de entrada/salida de la API
├── entity/          # Entidades JPA (tablas de BD)
├── enums/           # Divisa, TipoTransaccion, EstadoTransaccion
├── exception/       # Excepciones de negocio y handler global
├── external/        # Clientes externos (PSE simulado, tasas de cambio)
├── repository/      # Interfaces JpaRepository
└── service/         # Lógica de negocio
```

## Variables de entorno

> Las credenciales del `docker-compose.yml` son **solo para desarrollo local**.
> En producción usar variables de entorno reales y nunca commitear secretos.

| Variable | Dev (default) | Descripción |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/minibank` | URL de BD |
| `SPRING_DATASOURCE_USERNAME` | `minibank` | Usuario BD |
| `SPRING_DATASOURCE_PASSWORD` | `minibank123` | Contraseña BD |
