-- =====================================================================
-- Proyecto final - Desarrollo de Software III - Universidad del Valle
-- Base de datos: tienda_db
-- Se ejecuta automaticamente al crear el contenedor MySQL
-- (montado en /docker-entrypoint-initdb.d/).
-- =====================================================================

SET NAMES utf8mb4;
SET time_zone = '-05:00';

CREATE DATABASE IF NOT EXISTS tienda_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tienda_db;

-- ---------------------------------------------------------------------
-- usuario (extra: autenticacion) - usuarios-service
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    rol           ENUM('ADMIN','VENDEDOR') NOT NULL DEFAULT 'VENDEDOR',
    activo        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_usuario_username UNIQUE (username)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- cliente (Tabla A principal) - usuarios-service
-- usuario_id = vendedor asignado (FK opcional a usuario)
-- ---------------------------------------------------------------------
CREATE TABLE cliente (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(80)  NOT NULL,
    apellido   VARCHAR(80)  NOT NULL,
    documento  VARCHAR(20)  NOT NULL,
    email      VARCHAR(120) NOT NULL,
    telefono   VARCHAR(20),
    direccion  VARCHAR(150),
    usuario_id BIGINT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_cliente_documento UNIQUE (documento),
    CONSTRAINT uk_cliente_email UNIQUE (email),
    CONSTRAINT fk_cliente_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario (id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE INDEX idx_cliente_nombre ON cliente (nombre, apellido);

-- ---------------------------------------------------------------------
-- producto (Tabla B principal) - inventario-service
-- ---------------------------------------------------------------------
CREATE TABLE producto (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo      VARCHAR(20)   NOT NULL,
    nombre      VARCHAR(120)  NOT NULL,
    descripcion VARCHAR(255),
    categoria   VARCHAR(60)   NOT NULL,
    precio      DECIMAL(12,2) NOT NULL,
    stock       INT           NOT NULL DEFAULT 0,
    activo      BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_producto_codigo UNIQUE (codigo),
    CONSTRAINT ck_producto_precio CHECK (precio >= 0),
    CONSTRAINT ck_producto_stock CHECK (stock >= 0)
) ENGINE=InnoDB;

CREATE INDEX idx_producto_categoria ON producto (categoria);
CREATE INDEX idx_producto_nombre ON producto (nombre);

-- ---------------------------------------------------------------------
-- movimiento_inventario (Tabla D: FK a producto) - inventario-service
-- ---------------------------------------------------------------------
CREATE TABLE movimiento_inventario (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    producto_id BIGINT       NOT NULL,
    tipo        ENUM('ENTRADA','SALIDA','AJUSTE') NOT NULL,
    cantidad    INT          NOT NULL,
    motivo      VARCHAR(150),
    fecha       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_movimiento_producto FOREIGN KEY (producto_id)
        REFERENCES producto (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_movimiento_fecha ON movimiento_inventario (fecha);

-- ---------------------------------------------------------------------
-- pedido (Tabla C, parte 1: FK a cliente) - pedidos-service
-- ---------------------------------------------------------------------
CREATE TABLE pedido (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    cliente_id    BIGINT        NOT NULL,
    fecha         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado        ENUM('PENDIENTE','PAGADO','ENVIADO','CANCELADO') NOT NULL DEFAULT 'PENDIENTE',
    total         DECIMAL(12,2) NOT NULL DEFAULT 0,
    observaciones VARCHAR(255),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (cliente_id)
        REFERENCES cliente (id)
) ENGINE=InnoDB;

CREATE INDEX idx_pedido_estado ON pedido (estado);

-- ---------------------------------------------------------------------
-- detalle_pedido (Tabla C, parte 2: FK a pedido y a producto) - pedidos-service
-- ---------------------------------------------------------------------
CREATE TABLE detalle_pedido (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id       BIGINT        NOT NULL,
    producto_id     BIGINT        NOT NULL,
    cantidad        INT           NOT NULL,
    precio_unitario DECIMAL(12,2) NOT NULL,
    subtotal        DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_detalle_pedido FOREIGN KEY (pedido_id)
        REFERENCES pedido (id) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id)
        REFERENCES producto (id),
    CONSTRAINT ck_detalle_cantidad CHECK (cantidad > 0)
) ENGINE=InnoDB;

-- =====================================================================
-- Datos iniciales
-- =====================================================================

-- Contrasenas: admin / admin123  -  vendedor / vendedor123 (hash BCrypt, costo 10)
INSERT INTO usuario (id, username, password_hash, rol, activo, created_at) VALUES
(1, 'admin',    '$2a$10$1rA20VMtlaCMTyH9554yN.8FUEqWkABa7FGaxZVK1F.gCdjNc9nWC', 'ADMIN',    TRUE, '2026-11-01 08:00:00'),
(2, 'vendedor', '$2a$10$Rn75Dk9ANDfnaypcU56FCOIrlB9L4f/EQYAJA.rsM/mYdPGCMSMNi', 'VENDEDOR', TRUE, '2026-11-01 08:05:00');

INSERT INTO cliente (id, nombre, apellido, documento, email, telefono, direccion, usuario_id, created_at) VALUES
(1, 'Laura',      'Gómez Rojas',      '1107456789', 'laura.gomez@gmail.com',        '3104567890', 'Cra. 45 # 12-34, Cali',          2,    '2026-11-03 09:10:00'),
(2, 'Andrés',     'Martínez Paz',     '1144123456', 'andres.martinez@hotmail.com',  '3157894561', 'Calle 5 # 38-20, Cali',          2,    '2026-11-04 10:20:00'),
(3, 'Valentina',  'Rodríguez Mejía',  '1006234567', 'valentina.rodriguez@gmail.com','3201234567', 'Av. Roosevelt # 30-15, Cali',    1,    '2026-11-05 11:00:00'),
(4, 'Juan David', 'Castillo Ruiz',    '94512345',   'jdcastillo@yahoo.com',         '3168529637', 'Calle 70 # 2N-45, Cali',         NULL, '2026-11-06 14:30:00'),
(5, 'Camila',     'Torres Vélez',     '1112345678', 'camila.torres@outlook.com',    '3014567812', 'Cra. 100 # 16-20, Cali',         2,    '2026-11-08 16:45:00'),
(6, 'Diego',      'Herrera Cano',     '16789012',   'diego.herrera@gmail.com',      '3176543210', 'Calle 13 # 80-60, Cali',         NULL, '2026-11-10 08:15:00'),
(7, 'Mariana',    'López Quintero',   '1130987654', 'mariana.lopez@gmail.com',      '3125556677', 'Cra. 1 # 56-30, Cali',           1,    '2026-11-12 13:05:00'),
(8, 'Sebastián',  'Ramírez Ospina',   '1059876543', 'sebastian.ramirez@gmail.com',  '3189990011', 'Av. Pasoancho # 70-12, Cali',    NULL, '2026-11-15 17:40:00');

INSERT INTO producto (id, codigo, nombre, descripcion, categoria, precio, stock, activo, created_at) VALUES
(1,  'P001', 'Arroz Diana 1 kg',            'Arroz blanco de grano largo',          'Abarrotes', 4800.00,  120, TRUE, '2026-11-01 09:00:00'),
(2,  'P002', 'Aceite Premier 1 L',          'Aceite vegetal de soya',               'Abarrotes', 12500.00, 45,  TRUE, '2026-11-01 09:00:00'),
(3,  'P003', 'Azúcar Manuelita 1 kg',       'Azúcar blanca refinada',               'Abarrotes', 4200.00,  80,  TRUE, '2026-11-01 09:00:00'),
(4,  'P004', 'Café Sello Rojo 500 g',       'Café tostado y molido',                'Abarrotes', 16900.00, 30,  TRUE, '2026-11-01 09:00:00'),
(5,  'P005', 'Fríjol Bola Roja 500 g',      'Fríjol seco seleccionado',             'Abarrotes', 6900.00,  4,   TRUE, '2026-11-01 09:00:00'),
(6,  'P006', 'Gaseosa Colombiana 1.5 L',    'Bebida gaseosa sabor a kola',          'Bebidas',   5200.00,  60,  TRUE, '2026-11-01 09:00:00'),
(7,  'P007', 'Agua Cristal 600 ml',         'Agua potable sin gas',                 'Bebidas',   1800.00,  100, TRUE, '2026-11-01 09:00:00'),
(8,  'P008', 'Jugo Hit Mango 1 L',          'Bebida de fruta sabor mango',          'Bebidas',   4500.00,  3,   TRUE, '2026-11-01 09:00:00'),
(9,  'P009', 'Detergente Fab 1 kg',         'Detergente en polvo para ropa',        'Aseo',      11900.00, 25,  TRUE, '2026-11-01 09:00:00'),
(10, 'P010', 'Jabón Rey x3',                'Jabón en barra para ropa, paquete x3', 'Aseo',      6500.00,  40,  TRUE, '2026-11-01 09:00:00'),
(11, 'P011', 'Papel higiénico Familia x4',  'Papel higiénico doble hoja',           'Aseo',      9800.00,  2,   TRUE, '2026-11-01 09:00:00'),
(12, 'P012', 'Leche Alquería 1.1 L',        'Leche entera UHT',                     'Lácteos',   4600.00,  50,  TRUE, '2026-11-01 09:00:00'),
(13, 'P013', 'Queso campesino 500 g',       'Queso fresco campesino',               'Lácteos',   11500.00, 15,  TRUE, '2026-11-01 09:00:00'),
(14, 'P014', 'Papas Margarita 110 g',       'Papas fritas sabor natural',           'Snacks',    3900.00,  70,  TRUE, '2026-11-01 09:00:00'),
(15, 'P015', 'Chocolatina Jet x12',         'Chocolatinas de leche, caja x12',      'Snacks',    14800.00, 20,  TRUE, '2026-11-01 09:00:00');

INSERT INTO movimiento_inventario (id, producto_id, tipo, cantidad, motivo, fecha) VALUES
(1,  1,  'ENTRADA', 100, 'Compra a proveedor',      '2026-11-02 08:30:00'),
(2,  6,  'ENTRADA', 48,  'Compra a proveedor',      '2026-11-02 08:45:00'),
(3,  12, 'ENTRADA', 36,  'Reposición semanal',      '2026-11-09 09:00:00'),
(4,  11, 'AJUSTE',  -3,  'Producto averiado',       '2026-11-14 17:20:00'),
(5,  4,  'SALIDA',  2,   'Pedido #1',               '2026-11-20 10:15:00'),
(6,  1,  'SALIDA',  3,   'Pedido #1',               '2026-11-20 10:15:00'),
(7,  9,  'SALIDA',  1,   'Pedido #2',               '2026-11-22 15:40:00'),
(8,  14, 'ENTRADA', 50,  'Compra a proveedor',      '2026-11-23 08:10:00'),
(9,  8,  'AJUSTE',  -2,  'Producto vencido',        '2026-11-24 18:00:00'),
(10, 13, 'SALIDA',  2,   'Pedido #3',               '2026-11-25 09:05:00');

INSERT INTO pedido (id, cliente_id, fecha, estado, total, observaciones) VALUES
(1, 1, '2026-11-20 10:15:00', 'PAGADO',    66600.00, 'Entrega en portería'),
(2, 3, '2026-11-22 15:40:00', 'ENVIADO',   24900.00, 'Pago en efectivo'),
(3, 2, '2026-11-25 09:05:00', 'PENDIENTE', 58100.00, NULL),
(4, 5, '2026-11-28 18:20:00', 'PAGADO',    46500.00, 'Cliente frecuente'),
(5, 7, '2026-12-01 11:30:00', 'CANCELADO', 22100.00, 'Cancelado por el cliente'),
(6, 4, '2026-12-05 16:45:00', 'PENDIENTE', 54100.00, 'Llamar antes de entregar');

INSERT INTO detalle_pedido (id, pedido_id, producto_id, cantidad, precio_unitario, subtotal) VALUES
-- Pedido 1: 33.800 + 14.400 + 18.400 = 66.600
(1,  1, 4,  2, 16900.00, 33800.00),
(2,  1, 1,  3, 4800.00,  14400.00),
(3,  1, 12, 4, 4600.00,  18400.00),
-- Pedido 2: 11.900 + 13.000 = 24.900
(4,  2, 9,  1, 11900.00, 11900.00),
(5,  2, 10, 2, 6500.00,  13000.00),
-- Pedido 3: 23.000 + 15.600 + 19.500 = 58.100
(6,  3, 13, 2, 11500.00, 23000.00),
(7,  3, 6,  3, 5200.00,  15600.00),
(8,  3, 14, 5, 3900.00,  19500.00),
-- Pedido 4: 12.500 + 8.400 + 10.800 + 14.800 = 46.500
(9,  4, 2,  1, 12500.00, 12500.00),
(10, 4, 3,  2, 4200.00,  8400.00),
(11, 4, 7,  6, 1800.00,  10800.00),
(12, 4, 15, 1, 14800.00, 14800.00),
-- Pedido 5: 10.400 + 11.700 = 22.100
(13, 5, 6,  2, 5200.00,  10400.00),
(14, 5, 14, 3, 3900.00,  11700.00),
-- Pedido 6: 27.600 + 9.600 + 16.900 = 54.100
(15, 6, 12, 6, 4600.00,  27600.00),
(16, 6, 1,  2, 4800.00,  9600.00),
(17, 6, 4,  1, 16900.00, 16900.00);
