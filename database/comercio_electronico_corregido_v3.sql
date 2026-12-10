-- ============================================================
-- Proyecto: Comercio electrónico
-- Motor: MySQL 8.4 / InnoDB
-- Codificación: utf8mb4
-- Zona horaria de almacenamiento: UTC
-- Moneda: COP
--
-- ============================================================

CREATE DATABASE IF NOT EXISTS comercio_electronico
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE comercio_electronico;

SET NAMES utf8mb4;
SET time_zone = '+00:00';

-- ============================================================
-- 1. CATÁLOGOS DE ESTADOS Y CATÁLOGOS GENERALES
-- ============================================================

CREATE TABLE IF NOT EXISTS estados_usuarios (
    id_estado_usuario BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    descripcion VARCHAR(255) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_estado_usuario),
    UNIQUE KEY uk_estados_usuarios_codigo (codigo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS estados_productos (
    id_estado_producto BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    descripcion VARCHAR(255) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_estado_producto),
    UNIQUE KEY uk_estados_productos_codigo (codigo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS estados_categorias (
    id_estado_categoria BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    descripcion VARCHAR(255) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_estado_categoria),
    UNIQUE KEY uk_estados_categorias_codigo (codigo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS estados_ordenes (
    id_estado_orden BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    descripcion VARCHAR(255) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_estado_orden),
    UNIQUE KEY uk_estados_ordenes_codigo (codigo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS estados_pagos (
    id_estado_pago BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    descripcion VARCHAR(255) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_estado_pago),
    UNIQUE KEY uk_estados_pagos_codigo (codigo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS roles (
    id_rol BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL,
    descripcion VARCHAR(255) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id_rol),
    UNIQUE KEY uk_roles_nombre (nombre)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS metodos_pago (
    id_metodo_pago BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(40) NOT NULL,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(255) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id_metodo_pago),
    UNIQUE KEY uk_metodos_pago_codigo (codigo),
    UNIQUE KEY uk_metodos_pago_nombre (nombre)
) ENGINE=InnoDB;

-- ============================================================
-- 2. USUARIOS, ROLES Y DIRECCIONES
-- ============================================================

CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombres VARCHAR(120) NOT NULL,
    apellidos VARCHAR(120) NOT NULL,
    correo_electronico VARCHAR(190) NOT NULL,
    contrasena_hash VARCHAR(255) NOT NULL,
    telefono VARCHAR(30) NULL,
    id_estado_usuario BIGINT UNSIGNED NOT NULL,
    fecha_creacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    fecha_actualizacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    fecha_eliminacion_logica DATETIME(6) NULL,
    PRIMARY KEY (id_usuario),
    UNIQUE KEY uk_usuarios_correo (correo_electronico),
    KEY idx_usuarios_estado (id_estado_usuario),
    CONSTRAINT fk_usuarios_estado FOREIGN KEY (id_estado_usuario)
      REFERENCES estados_usuarios (id_estado_usuario) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS usuarios_roles (
    id_usuario BIGINT UNSIGNED NOT NULL,
    id_rol BIGINT UNSIGNED NOT NULL,
    fecha_asignacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id_usuario, id_rol),
    KEY idx_usuarios_roles_rol (id_rol),
    CONSTRAINT fk_usuarios_roles_usuario FOREIGN KEY (id_usuario)
      REFERENCES usuarios (id_usuario) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_usuarios_roles_rol FOREIGN KEY (id_rol)
      REFERENCES roles (id_rol) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS direcciones_clientes (
    id_direccion BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_usuario BIGINT UNSIGNED NOT NULL,
    alias VARCHAR(60) NULL,
    destinatario VARCHAR(180) NOT NULL,
    telefono_contacto VARCHAR(30) NULL,
    direccion VARCHAR(255) NOT NULL,
    complemento VARCHAR(255) NULL,
    ciudad VARCHAR(100) NOT NULL,
    departamento VARCHAR(100) NOT NULL,
    codigo_postal VARCHAR(20) NULL,
    pais VARCHAR(80) NOT NULL DEFAULT 'Colombia',
    es_predeterminada BOOLEAN NOT NULL DEFAULT FALSE,
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    direccion_predeterminada_usuario_id BIGINT UNSIGNED
      GENERATED ALWAYS AS (CASE WHEN es_predeterminada = TRUE AND activa = TRUE THEN id_usuario ELSE NULL END) STORED,
    fecha_creacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    fecha_actualizacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id_direccion),
    UNIQUE KEY uk_direccion_predeterminada_usuario (direccion_predeterminada_usuario_id),
    UNIQUE KEY uk_direcciones_id_usuario (id_direccion, id_usuario),
    KEY idx_direcciones_usuario (id_usuario),
    CONSTRAINT fk_direcciones_usuario FOREIGN KEY (id_usuario)
      REFERENCES usuarios (id_usuario) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

-- ============================================================
-- 3. MARCAS, CATEGORÍAS Y PRODUCTOS
-- ============================================================

CREATE TABLE IF NOT EXISTS marcas (
    id_marca BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(255) NULL,
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id_marca),
    UNIQUE KEY uk_marcas_nombre (nombre)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS categorias (
    id_categoria BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_categoria_padre BIGINT UNSIGNED NULL,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(255) NULL,
    id_estado_categoria BIGINT UNSIGNED NOT NULL,
    fecha_creacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    fecha_actualizacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    fecha_eliminacion_logica DATETIME(6) NULL,
    PRIMARY KEY (id_categoria),
    UNIQUE KEY uk_categoria_nombre_padre (nombre, id_categoria_padre),
    KEY idx_categorias_padre (id_categoria_padre),
    KEY idx_categorias_estado (id_estado_categoria),
    CONSTRAINT fk_categorias_padre FOREIGN KEY (id_categoria_padre)
      REFERENCES categorias (id_categoria) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_categorias_estado FOREIGN KEY (id_estado_categoria)
      REFERENCES estados_categorias (id_estado_categoria) ON DELETE RESTRICT ON UPDATE RESTRICT
    -- La regla que impide que una categoría sea su propia categoría padre
    -- se valida en la lógica de negocio, porque MySQL no permite referenciar
    -- una columna AUTO_INCREMENT desde una restricción CHECK.
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS productos (
    id_producto BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    sku VARCHAR(80) NOT NULL,
    nombre VARCHAR(180) NOT NULL,
    descripcion TEXT NULL,
    precio_venta DECIMAL(15,2) NOT NULL,
    id_categoria BIGINT UNSIGNED NOT NULL,
    id_marca BIGINT UNSIGNED NOT NULL,
    id_estado_producto BIGINT UNSIGNED NOT NULL,
    fecha_creacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    fecha_actualizacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    fecha_eliminacion_logica DATETIME(6) NULL,
    PRIMARY KEY (id_producto),
    UNIQUE KEY uk_productos_sku (sku),
    KEY idx_productos_nombre (nombre),
    KEY idx_productos_categoria_estado (id_categoria, id_estado_producto),
    KEY idx_productos_marca (id_marca),
    KEY idx_productos_precio (precio_venta),
    CONSTRAINT fk_productos_categoria FOREIGN KEY (id_categoria)
      REFERENCES categorias (id_categoria) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_productos_marca FOREIGN KEY (id_marca)
      REFERENCES marcas (id_marca) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_productos_estado FOREIGN KEY (id_estado_producto)
      REFERENCES estados_productos (id_estado_producto) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_productos_precio CHECK (precio_venta >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS inventarios (
    id_inventario BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_producto BIGINT UNSIGNED NOT NULL,
    stock_actual INT UNSIGNED NOT NULL DEFAULT 0 COMMENT 'Existencias físicas, incluidas las reservadas',
    stock_reservado INT UNSIGNED NOT NULL DEFAULT 0,
    fecha_creacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    fecha_actualizacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    stock_disponible INT UNSIGNED
      GENERATED ALWAYS AS (GREATEST(stock_actual - stock_reservado, 0)) STORED,
    PRIMARY KEY (id_inventario),
    UNIQUE KEY uk_inventarios_producto (id_producto),
    CONSTRAINT fk_inventarios_producto FOREIGN KEY (id_producto)
      REFERENCES productos (id_producto) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_inventarios_reserva CHECK (stock_reservado <= stock_actual)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS imagenes_productos (
    id_imagen_producto BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_producto BIGINT UNSIGNED NOT NULL,
    url_imagen VARCHAR(1000) NOT NULL,
    texto_alternativo VARCHAR(255) NULL,
    es_principal BOOLEAN NOT NULL DEFAULT FALSE,
    orden_visualizacion INT UNSIGNED NOT NULL DEFAULT 0,
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    producto_imagen_principal_id BIGINT UNSIGNED
      GENERATED ALWAYS AS (CASE WHEN es_principal = TRUE AND activa = TRUE THEN id_producto ELSE NULL END) STORED,
    fecha_creacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id_imagen_producto),
    UNIQUE KEY uk_imagen_principal_producto (producto_imagen_principal_id),
    KEY idx_imagenes_producto (id_producto),
    CONSTRAINT fk_imagenes_producto FOREIGN KEY (id_producto)
      REFERENCES productos (id_producto) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

-- ============================================================
-- 4. ATRIBUTOS DINÁMICOS DE PRODUCTOS
-- ============================================================

CREATE TABLE IF NOT EXISTS atributos_productos (
    id_atributo BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_categoria BIGINT UNSIGNED NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    tipo_dato ENUM('TEXTO','NUMERICO','LOGICO') NOT NULL,
    descripcion VARCHAR(255) NULL,
    obligatorio BOOLEAN NOT NULL DEFAULT FALSE,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id_atributo),
    UNIQUE KEY uk_atributo_categoria_nombre (id_categoria, nombre),
    CONSTRAINT fk_atributos_categoria FOREIGN KEY (id_categoria)
      REFERENCES categorias (id_categoria) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS valores_atributos_productos (
    id_valor_atributo BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_producto BIGINT UNSIGNED NOT NULL,
    id_atributo BIGINT UNSIGNED NOT NULL,
    valor_texto TEXT NULL,
    valor_numerico DECIMAL(20,6) NULL,
    valor_logico BOOLEAN NULL,
    fecha_creacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    fecha_actualizacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id_valor_atributo),
    UNIQUE KEY uk_producto_atributo (id_producto, id_atributo),
    KEY idx_valores_atributo (id_atributo),
    CONSTRAINT fk_valores_producto FOREIGN KEY (id_producto)
      REFERENCES productos (id_producto) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_valores_atributo FOREIGN KEY (id_atributo)
      REFERENCES atributos_productos (id_atributo) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_valor_atributo_unico CHECK (
      (valor_texto IS NOT NULL) + (valor_numerico IS NOT NULL) + (valor_logico IS NOT NULL) = 1
    )
) ENGINE=InnoDB;

-- ============================================================
-- 5. CARRITOS Y DETALLES DEL CARRITO
-- ============================================================

CREATE TABLE IF NOT EXISTS carritos (
    id_carrito BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_usuario BIGINT UNSIGNED NOT NULL,
    estado ENUM('ACTIVO','FINALIZADO') NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    fecha_actualizacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    fecha_finalizacion DATETIME(6) NULL,
    usuario_activo_id BIGINT UNSIGNED
      GENERATED ALWAYS AS (CASE WHEN estado = 'ACTIVO' THEN id_usuario ELSE NULL END) STORED,
    PRIMARY KEY (id_carrito),
    UNIQUE KEY uk_carrito_activo_usuario (usuario_activo_id),
    KEY idx_carritos_usuario (id_usuario),
    CONSTRAINT fk_carritos_usuario FOREIGN KEY (id_usuario)
      REFERENCES usuarios (id_usuario) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalles_carrito (
    id_detalle_carrito BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_carrito BIGINT UNSIGNED NOT NULL,
    id_producto BIGINT UNSIGNED NOT NULL,
    cantidad INT UNSIGNED NOT NULL,
    precio_referencia DECIMAL(15,2) NOT NULL,
    fecha_agregado DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    fecha_actualizacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id_detalle_carrito),
    UNIQUE KEY uk_carrito_producto (id_carrito, id_producto),
    KEY idx_detalles_carrito_producto (id_producto),
    CONSTRAINT fk_detalles_carrito_carrito FOREIGN KEY (id_carrito)
      REFERENCES carritos (id_carrito) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_detalles_carrito_producto FOREIGN KEY (id_producto)
      REFERENCES productos (id_producto) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_detalle_carrito_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_detalle_carrito_precio CHECK (precio_referencia >= 0)
) ENGINE=InnoDB;

-- ============================================================
-- 6. REGLAS DE DESCUENTO, ÓRDENES Y DETALLES
-- ============================================================

CREATE TABLE IF NOT EXISTS reglas_descuento (
    id_regla_descuento BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(50) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    tipo ENUM('PROMOCIONAL','ALEATORIO','CLIENTE_FRECUENTE') NOT NULL,
    porcentaje DECIMAL(5,2) NOT NULL,
    fecha_inicio DATETIME(6) NULL,
    fecha_fin DATETIME(6) NULL,
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    descripcion VARCHAR(255) NULL,
    fecha_creacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id_regla_descuento),
    UNIQUE KEY uk_reglas_descuento_codigo (codigo),
    CONSTRAINT chk_regla_descuento_porcentaje CHECK (porcentaje >= 0 AND porcentaje <= 100),
    CONSTRAINT chk_regla_descuento_fechas CHECK (fecha_fin IS NULL OR fecha_inicio IS NULL OR fecha_fin >= fecha_inicio)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ordenes (
    id_orden BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    numero_orden VARCHAR(40) NOT NULL,
    id_usuario BIGINT UNSIGNED NOT NULL,
    id_estado_orden BIGINT UNSIGNED NOT NULL,
    id_direccion BIGINT UNSIGNED NULL,
    -- Instantánea de la dirección para preservar los datos históricos de entrega.
    destinatario_entrega VARCHAR(180) NOT NULL,
    telefono_entrega VARCHAR(30) NULL,
    direccion_entrega VARCHAR(255) NOT NULL,
    complemento_entrega VARCHAR(255) NULL,
    ciudad_entrega VARCHAR(100) NOT NULL,
    departamento_entrega VARCHAR(100) NOT NULL,
    codigo_postal_entrega VARCHAR(20) NULL,
    pais_entrega VARCHAR(80) NOT NULL DEFAULT 'Colombia',
    subtotal DECIMAL(15,2) NOT NULL,
    total_descuentos DECIMAL(15,2) NOT NULL DEFAULT 0,
    total DECIMAL(15,2) NOT NULL,
    moneda CHAR(3) NOT NULL DEFAULT 'COP',
    fecha_orden DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    fecha_actualizacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    fecha_confirmacion DATETIME(6) NULL,
    fecha_completada DATETIME(6) NULL,
    fecha_cancelacion DATETIME(6) NULL,
    PRIMARY KEY (id_orden),
    UNIQUE KEY uk_ordenes_numero (numero_orden),
    KEY idx_ordenes_usuario_fecha (id_usuario, fecha_orden),
    KEY idx_ordenes_estado_fecha (id_estado_orden, fecha_orden),
    KEY idx_ordenes_direccion_usuario (id_direccion, id_usuario),
    CONSTRAINT fk_ordenes_usuario FOREIGN KEY (id_usuario)
      REFERENCES usuarios (id_usuario) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_ordenes_estado FOREIGN KEY (id_estado_orden)
      REFERENCES estados_ordenes (id_estado_orden) ON DELETE RESTRICT ON UPDATE RESTRICT,
    -- La FK compuesta garantiza que la dirección pertenezca al mismo usuario de la orden.
    CONSTRAINT fk_ordenes_direccion_usuario FOREIGN KEY (id_direccion, id_usuario)
      REFERENCES direcciones_clientes (id_direccion, id_usuario) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_ordenes_importes CHECK (subtotal >= 0 AND total_descuentos >= 0 AND total >= 0),
    CONSTRAINT chk_ordenes_descuento_subtotal CHECK (total_descuentos <= subtotal)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalles_orden (
    id_detalle_orden BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_orden BIGINT UNSIGNED NOT NULL,
    id_producto BIGINT UNSIGNED NOT NULL,
    nombre_producto_snapshot VARCHAR(180) NOT NULL,
    sku_snapshot VARCHAR(80) NOT NULL,
    cantidad INT UNSIGNED NOT NULL,
    precio_unitario DECIMAL(15,2) NOT NULL,
    subtotal_linea DECIMAL(15,2) NOT NULL,
    descuento_linea DECIMAL(15,2) NOT NULL DEFAULT 0,
    total_linea DECIMAL(15,2) NOT NULL,
    PRIMARY KEY (id_detalle_orden),
    UNIQUE KEY uk_detalle_orden_id_orden (id_detalle_orden, id_orden),
    KEY idx_detalles_orden_orden (id_orden),
    KEY idx_detalles_orden_producto (id_producto),
    CONSTRAINT fk_detalles_orden_orden FOREIGN KEY (id_orden)
      REFERENCES ordenes (id_orden) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_detalles_orden_producto FOREIGN KEY (id_producto)
      REFERENCES productos (id_producto) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_detalles_orden_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_detalles_orden_importes CHECK (
      precio_unitario >= 0 AND subtotal_linea >= 0 AND descuento_linea >= 0 AND total_linea >= 0
      AND descuento_linea <= subtotal_linea
    )
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS descuentos_orden (
    id_descuento_orden BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_orden BIGINT UNSIGNED NOT NULL,
    id_regla_descuento BIGINT UNSIGNED NOT NULL,
    codigo_regla_snapshot VARCHAR(50) NOT NULL,
    nombre_regla_snapshot VARCHAR(120) NOT NULL,
    tipo_descuento_snapshot ENUM('PROMOCIONAL','ALEATORIO','CLIENTE_FRECUENTE') NOT NULL,
    porcentaje_aplicado DECIMAL(5,2) NOT NULL,
    base_calculo DECIMAL(15,2) NOT NULL,
    valor_descontado DECIMAL(15,2) NOT NULL,
    fecha_aplicacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id_descuento_orden),
    KEY idx_descuentos_orden_orden (id_orden),
    KEY idx_descuentos_orden_regla (id_regla_descuento),
    CONSTRAINT fk_descuentos_orden_orden FOREIGN KEY (id_orden)
      REFERENCES ordenes (id_orden) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_descuentos_orden_regla FOREIGN KEY (id_regla_descuento)
      REFERENCES reglas_descuento (id_regla_descuento) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_descuentos_orden_porcentaje CHECK (porcentaje_aplicado >= 0 AND porcentaje_aplicado <= 100),
    CONSTRAINT chk_descuentos_orden_valores CHECK (base_calculo >= 0 AND valor_descontado >= 0)
) ENGINE=InnoDB;

-- ============================================================
-- 7. PAGOS
-- ============================================================

CREATE TABLE IF NOT EXISTS pagos (
    id_pago BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_orden BIGINT UNSIGNED NOT NULL,
    id_usuario BIGINT UNSIGNED NOT NULL COMMENT 'Usuario que registra o gestiona el pago; usar usuario técnico para procesos automáticos',
    id_metodo_pago BIGINT UNSIGNED NOT NULL,
    id_estado_pago BIGINT UNSIGNED NOT NULL,
    referencia_pago VARCHAR(120) NULL,
    valor_pago DECIMAL(15,2) NOT NULL,
    observaciones VARCHAR(500) NULL,
    fecha_pago DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    fecha_actualizacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id_pago),
    KEY idx_pagos_orden (id_orden),
    KEY idx_pagos_usuario (id_usuario),
    KEY idx_pagos_metodo (id_metodo_pago),
    KEY idx_pagos_estado (id_estado_pago),
    CONSTRAINT fk_pagos_orden FOREIGN KEY (id_orden)
      REFERENCES ordenes (id_orden) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_pagos_usuario FOREIGN KEY (id_usuario)
      REFERENCES usuarios (id_usuario) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_pagos_metodo FOREIGN KEY (id_metodo_pago)
      REFERENCES metodos_pago (id_metodo_pago) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_pagos_estado FOREIGN KEY (id_estado_pago)
      REFERENCES estados_pagos (id_estado_pago) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_pagos_valor CHECK (valor_pago > 0)
) ENGINE=InnoDB;

-- ============================================================
-- 8. MOVIMIENTOS DE INVENTARIO E HISTORIAL DE PRECIOS
-- ============================================================

CREATE TABLE IF NOT EXISTS movimientos_inventario (
    id_movimiento_inventario BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_producto BIGINT UNSIGNED NOT NULL,
    id_usuario BIGINT UNSIGNED NOT NULL COMMENT 'Usuario responsable o usuario técnico identificable',
    id_orden BIGINT UNSIGNED NULL,
    id_detalle_orden BIGINT UNSIGNED NULL,
    tipo_movimiento ENUM('ENTRADA','SALIDA','RESERVA','LIBERACION','AJUSTE_POSITIVO','AJUSTE_NEGATIVO') NOT NULL,
    cantidad INT UNSIGNED NOT NULL,
    stock_fisico_anterior INT UNSIGNED NOT NULL,
    stock_fisico_posterior INT UNSIGNED NOT NULL,
    stock_reservado_anterior INT UNSIGNED NOT NULL,
    stock_reservado_posterior INT UNSIGNED NOT NULL,
    motivo VARCHAR(255) NULL,
    fecha_movimiento DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id_movimiento_inventario),
    KEY idx_movimientos_producto_fecha (id_producto, fecha_movimiento),
    KEY idx_movimientos_usuario_fecha (id_usuario, fecha_movimiento),
    KEY idx_movimientos_orden (id_orden),
    KEY idx_movimientos_detalle_orden (id_detalle_orden, id_orden),
    CONSTRAINT fk_movimientos_producto FOREIGN KEY (id_producto)
      REFERENCES productos (id_producto) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_movimientos_usuario FOREIGN KEY (id_usuario)
      REFERENCES usuarios (id_usuario) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_movimientos_orden FOREIGN KEY (id_orden)
      REFERENCES ordenes (id_orden) ON DELETE RESTRICT ON UPDATE RESTRICT,
    -- Si se informa el detalle, la FK compuesta garantiza que pertenezca a la orden indicada.
    CONSTRAINT fk_movimientos_detalle_orden FOREIGN KEY (id_detalle_orden, id_orden)
      REFERENCES detalles_orden (id_detalle_orden, id_orden) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_movimientos_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_movimientos_stock_reservado CHECK (
      stock_reservado_anterior <= stock_fisico_anterior
      AND stock_reservado_posterior <= stock_fisico_posterior
    ),
    CONSTRAINT chk_movimientos_detalle_requiere_orden CHECK (id_detalle_orden IS NULL OR id_orden IS NOT NULL)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS historial_precios_productos (
    id_historial_precio BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_producto BIGINT UNSIGNED NOT NULL,
    id_usuario BIGINT UNSIGNED NOT NULL,
    precio_anterior DECIMAL(15,2) NOT NULL,
    precio_nuevo DECIMAL(15,2) NOT NULL,
    motivo VARCHAR(255) NULL,
    fecha_cambio DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id_historial_precio),
    KEY idx_historial_precios_producto_fecha (id_producto, fecha_cambio),
    KEY idx_historial_precios_usuario_fecha (id_usuario, fecha_cambio),
    CONSTRAINT fk_historial_precios_producto FOREIGN KEY (id_producto)
      REFERENCES productos (id_producto) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_historial_precios_usuario FOREIGN KEY (id_usuario)
      REFERENCES usuarios (id_usuario) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_historial_precios CHECK (precio_anterior >= 0 AND precio_nuevo >= 0)
) ENGINE=InnoDB;

-- ============================================================
-- 9. AUDITORÍA Y CONFIGURACIÓN DEL SISTEMA
-- ============================================================

CREATE TABLE IF NOT EXISTS auditoria (
    id_auditoria BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_usuario BIGINT UNSIGNED NULL,
    accion VARCHAR(80) NOT NULL,
    entidad VARCHAR(100) NOT NULL,
    identificador_registro VARCHAR(100) NULL,
    datos_anteriores JSON NULL,
    datos_nuevos JSON NULL,
    direccion_ip VARCHAR(45) NULL,
    agente_usuario VARCHAR(500) NULL,
    fecha_evento DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id_auditoria),
    KEY idx_auditoria_usuario_fecha (id_usuario, fecha_evento),
    KEY idx_auditoria_entidad_fecha (entidad, fecha_evento),
    CONSTRAINT fk_auditoria_usuario FOREIGN KEY (id_usuario)
      REFERENCES usuarios (id_usuario) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS configuraciones_sistema (
    id_configuracion BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    clave VARCHAR(120) NOT NULL,
    valor VARCHAR(1000) NOT NULL,
    descripcion VARCHAR(255) NULL,
    tipo_dato ENUM('TEXTO','NUMERICO','BOOLEANO','FECHA','JSON') NOT NULL DEFAULT 'TEXTO',
    editable BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    fecha_actualizacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id_configuracion),
    UNIQUE KEY uk_configuraciones_clave (clave)
) ENGINE=InnoDB;

-- ============================================================
-- 10. DATOS INICIALES DE CATÁLOGOS
-- ============================================================

INSERT INTO estados_usuarios (codigo, nombre, descripcion) VALUES
('ACTIVO', 'Activo', 'Usuario habilitado para iniciar sesión'),
('INACTIVO', 'Inactivo', 'Usuario deshabilitado'),
('BLOQUEADO', 'Bloqueado', 'Usuario bloqueado para iniciar sesión') AS nuevo
ON DUPLICATE KEY UPDATE nombre = nuevo.nombre, descripcion = nuevo.descripcion;

INSERT INTO estados_productos (codigo, nombre, descripcion) VALUES
('ACTIVO', 'Activo', 'Producto disponible para nuevas compras'),
('INACTIVO', 'Inactivo', 'Producto no disponible para nuevas compras') AS nuevo
ON DUPLICATE KEY UPDATE nombre = nuevo.nombre, descripcion = nuevo.descripcion;

INSERT INTO estados_categorias (codigo, nombre, descripcion) VALUES
('ACTIVA', 'Activa', 'Categoría habilitada'),
('INACTIVA', 'Inactiva', 'Categoría deshabilitada') AS nuevo
ON DUPLICATE KEY UPDATE nombre = nuevo.nombre, descripcion = nuevo.descripcion;

INSERT INTO estados_ordenes (codigo, nombre, descripcion) VALUES
('PENDIENTE', 'Pendiente', 'Orden registrada y pendiente de confirmación'),
('CONFIRMADA', 'Confirmada', 'Orden confirmada y con inventario reservado'),
('EN_PREPARACION', 'En preparación', 'Orden en preparación'),
('COMPLETADA', 'Completada', 'Orden completada'),
('CANCELADA', 'Cancelada', 'Orden cancelada') AS nuevo
ON DUPLICATE KEY UPDATE nombre = nuevo.nombre, descripcion = nuevo.descripcion;

INSERT INTO estados_pagos (codigo, nombre, descripcion) VALUES
('PENDIENTE', 'Pendiente', 'Pago pendiente de aprobación'),
('APROBADO', 'Aprobado', 'Pago aprobado'),
('RECHAZADO', 'Rechazado', 'Pago rechazado'),
('ANULADO', 'Anulado', 'Pago anulado') AS nuevo
ON DUPLICATE KEY UPDATE nombre = nuevo.nombre, descripcion = nuevo.descripcion;

INSERT INTO roles (nombre, descripcion) VALUES
('ADMINISTRADOR', 'Administra el sistema'),
('CLIENTE', 'Realiza compras en la plataforma') AS nuevo
ON DUPLICATE KEY UPDATE descripcion = nuevo.descripcion;

INSERT INTO metodos_pago (codigo, nombre, descripcion) VALUES
('EFECTIVO', 'Efectivo', 'Pago en efectivo'),
('TRANSFERENCIA_BANCARIA', 'Transferencia bancaria', 'Pago mediante transferencia bancaria'),
('TARJETA_CREDITO', 'Tarjeta de crédito', 'Registro de pago con tarjeta de crédito'),
('TARJETA_DEBITO', 'Tarjeta de débito', 'Registro de pago con tarjeta de débito'),
('OTRO', 'Otro', 'Otro método de pago') AS nuevo
ON DUPLICATE KEY UPDATE nombre = nuevo.nombre, descripcion = nuevo.descripcion;

INSERT INTO reglas_descuento (codigo, nombre, tipo, porcentaje, descripcion) VALUES
('PROMOCIONAL_10', 'Descuento promocional', 'PROMOCIONAL', 10.00, 'Descuento promocional sujeto al periodo configurado'),
('ALEATORIO_50', 'Descuento por orden aleatoria', 'ALEATORIO', 50.00, 'Reemplaza el descuento promocional cuando corresponde'),
('CLIENTE_FRECUENTE_5', 'Descuento cliente frecuente', 'CLIENTE_FRECUENTE', 5.00, 'Descuento adicional para clientes frecuentes') AS nuevo
ON DUPLICATE KEY UPDATE nombre = nuevo.nombre, tipo = nuevo.tipo, porcentaje = nuevo.porcentaje, descripcion = nuevo.descripcion;

INSERT INTO configuraciones_sistema (clave, valor, descripcion, tipo_dato) VALUES
('DESCUENTO_PROMOCIONAL_PORCENTAJE', '10', 'Porcentaje del descuento promocional', 'NUMERICO'),
('DESCUENTO_ALEATORIO_PORCENTAJE', '50', 'Porcentaje del descuento de orden aleatoria', 'NUMERICO'),
('DESCUENTO_CLIENTE_FRECUENTE_PORCENTAJE', '5', 'Porcentaje adicional para clientes frecuentes', 'NUMERICO'),
('CLIENTE_FRECUENTE_MINIMO_ORDENES', '5', 'Cantidad mínima de órdenes completadas para ser cliente frecuente', 'NUMERICO'),
('ZONA_HORARIA_NEGOCIO', 'America/Bogota', 'Zona horaria utilizada por las reglas del negocio', 'TEXTO'),
('MONEDA_SISTEMA', 'COP', 'Moneda de operación del comercio electrónico', 'TEXTO') AS nuevo
ON DUPLICATE KEY UPDATE valor = nuevo.valor, descripcion = nuevo.descripcion, tipo_dato = nuevo.tipo_dato;

-- Las fechas de inicio y fin de la promoción se dejan sin configurar.
-- Deben definirse mediante configuraciones_sistema antes de activar la promoción.

-- ============================================================
-- 11. NOTAS DE IMPLEMENTACIÓN IMPORTANTES
-- ============================================================
-- 1. Crear un usuario técnico identificable en usuarios y asignarle los
--    permisos necesarios para procesos automáticos antes de registrar
--    movimientos o pagos automáticos.
-- 2. La aplicación debe validar que un usuario tenga el rol CLIENTE para
--    operar carritos y el rol ADMINISTRADOR para funciones administrativas.
-- 3. La aplicación debe validar que el atributo asignado a un producto
--    corresponda a la categoría del producto y que el tipo de valor coincida
--    con atributos_productos.tipo_dato.
-- 4. La aplicación debe impedir ciclos en la jerarquía de categorías.
-- 5. La aplicación debe validar las transiciones permitidas de estados de
--    órdenes y pagos.
-- 6. Confirmar una orden debe reservar inventario dentro de una transacción;
--    completar debe descontar existencias físicas y reservas; cancelar una
--    orden confirmada/en preparación debe liberar la reserva.
-- 7. El saldo de pagos aprobados frente al total de la orden requiere una
--    validación transaccional con bloqueo de la orden; no puede garantizarse
--    mediante un CHECK convencional entre tablas.
-- 8. Los totales de orden y detalle deben calcularse y verificarse en la
--    aplicación dentro de la misma transacción.
-- 9. El descuento promocional del 10% y el aleatorio del 50% son excluyentes;
--    el descuento del 5% para cliente frecuente se aplica posteriormente
--    sobre la base resultante, según las reglas funcionales aprobadas.
-- 10. Las tablas de auditoría, movimientos de inventario e historial de
--     precios deben tratarse como registros inmutables desde la aplicación.
-- 11. La regla de una única dirección predeterminada activa por usuario y
--     una única imagen principal activa por producto se implementa mediante
--     columnas generadas e índices únicos.
-- 12. La restricción de un único carrito activo por usuario se implementa
--     mediante usuario_activo_id generado e índice UNIQUE.
-- ============================================================
-- ============================================================
-- 12. USUARIO ADMINISTRADOR DE PRUEBA
-- Correo: admin@comerciopro.com
-- Clave inicial: Admin1234
-- La contraseña se almacena con BCrypt (factor de costo 12).
-- Cambiar esta clave antes de utilizar el sistema en un entorno real.
-- ============================================================

INSERT INTO usuarios (
    nombres,
    apellidos,
    correo_electronico,
    contrasena_hash,
    id_estado_usuario
)
SELECT
    'Administrador',
    'ComercioPro',
    'admin@comerciopro.com',
    '$2a$12$j0A3oQAFX43w9XEZHoNxrOoJjsq1.5as3wR2FaIlipuywUMn4a3xu',
    eu.id_estado_usuario
FROM estados_usuarios eu
WHERE eu.codigo = 'ACTIVO'
ON DUPLICATE KEY UPDATE
    nombres = 'Administrador',
    apellidos = 'ComercioPro',
    contrasena_hash = '$2a$12$j0A3oQAFX43w9XEZHoNxrOoJjsq1.5as3wR2FaIlipuywUMn4a3xu',
    id_estado_usuario = (SELECT id_estado_usuario FROM estados_usuarios WHERE codigo = 'ACTIVO' LIMIT 1);

INSERT INTO usuarios_roles (id_usuario, id_rol)
SELECT u.id_usuario, r.id_rol
FROM usuarios u
JOIN roles r ON r.nombre = 'ADMINISTRADOR'
WHERE u.correo_electronico = 'admin@comerciopro.com'
ON DUPLICATE KEY UPDATE id_rol = VALUES(id_rol);