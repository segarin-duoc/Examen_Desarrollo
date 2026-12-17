CREATE DATABASE sa_street_food
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE sa_street_food;

CREATE TABLE cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,

    CHECK (telefono REGEXP '^[0-9]{9}$'),
    CHECK (CHAR_LENGTH(TRIM(nombre)) > 0)
);

CREATE TABLE pedido (
    id_pedido INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    codigo VARCHAR(8) NOT NULL UNIQUE,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    cantidad INT NOT NULL,

    modalidad ENUM(
        'LOCAL',
        'RETIRO'
    ) NOT NULL,

    estado ENUM(
        'RECIBIDO',
        'EN_PREPARACION',
        'LISTO',
        'ENTREGADO'
    ) NOT NULL DEFAULT 'RECIBIDO',

    tipo ENUM(
        'HAMBURGUESA',
        'PIZZA',
        'COMPLETO'
    ) NOT NULL,

    CONSTRAINT fk_pedido_cliente
        FOREIGN KEY (id_cliente)
        REFERENCES cliente(id_cliente),

    CHECK (cantidad BETWEEN 1 AND 10),
    CHECK (codigo REGEXP '^PED-[0-9]{4}$')
);

CREATE TABLE hamburguesa (
    id_pedido INT PRIMARY KEY,
    cantidad_carnes INT NOT NULL,
    combo BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT fk_hamburguesa_pedido
        FOREIGN KEY (id_pedido)
        REFERENCES pedido(id_pedido)
        ON DELETE CASCADE,

    CHECK (cantidad_carnes BETWEEN 1 AND 3),
    CHECK (combo IN (0, 1))
);

CREATE TABLE pizza (
    id_pedido INT PRIMARY KEY,

    tamano ENUM(
        'INDIVIDUAL',
        'MEDIANA',
        'FAMILIAR'
    ) NOT NULL,

    ingredientes_extra INT NOT NULL DEFAULT 0,

    CONSTRAINT fk_pizza_pedido
        FOREIGN KEY (id_pedido)
        REFERENCES pedido(id_pedido)
        ON DELETE CASCADE,

    CHECK (ingredientes_extra BETWEEN 0 AND 5)
);

CREATE TABLE completo (
    id_pedido INT PRIMARY KEY,

    variedad ENUM(
        'ITALIANO',
        'DINAMICO',
        'AS'
    ) NOT NULL,

    tamano ENUM(
        'NORMAL',
        'XL'
    ) NOT NULL,

    CONSTRAINT fk_completo_pedido
        FOREIGN KEY (id_pedido)
        REFERENCES pedido(id_pedido)
        ON DELETE CASCADE
);