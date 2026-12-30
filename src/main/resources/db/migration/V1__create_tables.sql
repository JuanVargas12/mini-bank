-- ============================================================
-- V1: Esquema inicial del mini banco
-- Flyway aplica esto UNA vez. Nunca modificar este archivo.
-- Para cambios futuros: crear V2__<descripcion>.sql
-- ============================================================

CREATE TABLE usuario (
    id               UUID         PRIMARY KEY,
    nombre           VARCHAR(255) NOT NULL,
    apellido         VARCHAR(255) NOT NULL,
    fecha_nacimiento DATE         NOT NULL,
    correo           VARCHAR(255) NOT NULL,
    contrasena_hash  VARCHAR(255) NOT NULL,
    foto_documento   VARCHAR(255),
    CONSTRAINT uk_usuario_correo UNIQUE (correo)
);

CREATE TABLE cuenta (
    id         UUID           PRIMARY KEY,
    usuario_id UUID           NOT NULL,
    divisa     VARCHAR(255)   NOT NULL,
    saldo      NUMERIC(19, 4) NOT NULL,
    CONSTRAINT fk_cuenta_usuario  FOREIGN KEY (usuario_id) REFERENCES usuario(id),
    CONSTRAINT uk_cuenta_usuario_divisa UNIQUE (usuario_id, divisa)
);

CREATE TABLE transaccion (
    id                UUID           PRIMARY KEY,
    cuenta_origen_id  UUID,
    cuenta_destino_id UUID           NOT NULL,
    monto_origen      NUMERIC(19, 4),
    monto_destino     NUMERIC(19, 4) NOT NULL,
    tasa_usada        NUMERIC(19, 8) NOT NULL,
    tipo              VARCHAR(255)   NOT NULL,
    estado            VARCHAR(255)   NOT NULL,
    fecha             TIMESTAMP(6)   NOT NULL,
    CONSTRAINT fk_transaccion_origen  FOREIGN KEY (cuenta_origen_id)  REFERENCES cuenta(id),
    CONSTRAINT fk_transaccion_destino FOREIGN KEY (cuenta_destino_id) REFERENCES cuenta(id)
);

CREATE TABLE tasa_cambio (
    id              UUID           PRIMARY KEY,
    divisa_origen   VARCHAR(255)   NOT NULL,
    divisa_destino  VARCHAR(255)   NOT NULL,
    tasa            NUMERIC(19, 8) NOT NULL,
    fecha           TIMESTAMP(6)   NOT NULL
);
