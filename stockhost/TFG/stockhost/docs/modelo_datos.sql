-- =====================================================================
-- StockHost · Modelo de datos completo (PostgreSQL)
-- =====================================================================
-- Este script documenta el modelo de datos previsto para TODO el proyecto.
-- En el Incremento 1 están implementadas las tablas marcadas con [I1];
-- el servidor las crea automáticamente a partir de las entidades JPA.
-- Las tablas marcadas con [I2] se implementarán en el Incremento 2.
-- =====================================================================

-- [I1] Local de hostelería. Toda la información cuelga de un local,
-- para que la ampliación a varios locales no obligue a cambiar el modelo.
CREATE TABLE local (
    id          BIGSERIAL PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    direccion   VARCHAR(200)
);

-- [I1] Usuarios y roles
CREATE TABLE usuario (
    id          BIGSERIAL PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    email       VARCHAR(120) NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,                -- hash BCrypt
    rol         VARCHAR(20)  NOT NULL CHECK (rol IN ('PROPIETARIO', 'ENCARGADO', 'EMPLEADO')),
    local_id    BIGINT       NOT NULL REFERENCES local(id),
    activo      BOOLEAN      NOT NULL DEFAULT TRUE
);

-- [I1] Categorías de producto (comunes a todos los locales)
CREATE TABLE categoria (
    id          BIGSERIAL PRIMARY KEY,
    nombre      VARCHAR(60) NOT NULL UNIQUE
);

-- [I1] Proveedores de cada local
CREATE TABLE proveedor (
    id                  BIGSERIAL PRIMARY KEY,
    nombre              VARCHAR(100) NOT NULL,
    cif                 VARCHAR(15),
    telefono            VARCHAR(20),
    email               VARCHAR(120),
    persona_contacto    VARCHAR(100),
    local_id            BIGINT  NOT NULL REFERENCES local(id),
    activo              BOOLEAN NOT NULL DEFAULT TRUE
);

-- [I1] Catálogo de productos de cada local
CREATE TABLE producto (
    id                      BIGSERIAL PRIMARY KEY,
    nombre                  VARCHAR(100)  NOT NULL,
    categoria_id            BIGINT        NOT NULL REFERENCES categoria(id),
    unidad                  VARCHAR(20)   NOT NULL,   -- UNIDAD, KG, LITRO, CAJA, BOTELLA, BARRIL
    precio_coste            NUMERIC(10,2) NOT NULL CHECK (precio_coste >= 0),
    stock_minimo            NUMERIC(10,2) NOT NULL CHECK (stock_minimo >= 0),
    perecedero              BOOLEAN       NOT NULL,
    proveedor_habitual_id   BIGINT        REFERENCES proveedor(id),
    local_id                BIGINT        NOT NULL REFERENCES local(id),
    activo                  BOOLEAN       NOT NULL DEFAULT TRUE
);

-- [I2] Lote: cada entrada de mercancía de un producto, con su caducidad.
-- El stock de un producto es la suma de la cantidad restante de sus lotes.
-- La lógica FEFO consume primero el lote con fecha_caducidad más próxima.
CREATE TABLE lote (
    id                  BIGSERIAL PRIMARY KEY,
    producto_id         BIGINT        NOT NULL REFERENCES producto(id),
    proveedor_id        BIGINT        REFERENCES proveedor(id),
    fecha_entrada       DATE          NOT NULL DEFAULT CURRENT_DATE,
    fecha_caducidad     DATE,                         -- NULL si el producto no es perecedero
    cantidad_inicial    NUMERIC(10,2) NOT NULL CHECK (cantidad_inicial > 0),
    cantidad_restante   NUMERIC(10,2) NOT NULL CHECK (cantidad_restante >= 0),
    coste_unitario      NUMERIC(10,2) NOT NULL CHECK (coste_unitario >= 0)
);

-- [I2] Movimiento: cada cambio de stock queda registrado (trazabilidad)
CREATE TABLE movimiento (
    id              BIGSERIAL PRIMARY KEY,
    lote_id         BIGINT        NOT NULL REFERENCES lote(id),
    tipo            VARCHAR(20)   NOT NULL CHECK (tipo IN ('ENTRADA', 'CONSUMO', 'MERMA', 'AJUSTE')),
    cantidad        NUMERIC(10,2) NOT NULL,
    motivo_merma    VARCHAR(20)   CHECK (motivo_merma IN ('CADUCADO', 'ROTO', 'MAL_ESTADO', 'OTRO')),
    observaciones   VARCHAR(200),
    fecha_hora      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_id      BIGINT        NOT NULL REFERENCES usuario(id)
);

-- Índices para las consultas más habituales
CREATE INDEX idx_producto_local   ON producto(local_id, activo);
CREATE INDEX idx_proveedor_local  ON proveedor(local_id, activo);
CREATE INDEX idx_lote_fefo        ON lote(producto_id, fecha_caducidad) WHERE cantidad_restante > 0;
CREATE INDEX idx_movimiento_fecha ON movimiento(fecha_hora);
