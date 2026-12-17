INSERT INTO cliente (rut, nombre, telefono)
VALUES
('11111111-1', 'Cliente Prueba 1', '900000001'),
('22222222-2', 'Cliente Prueba 2', '900000002'),
('33333333-3', 'Cliente Prueba 3', '900000003'),
('44444444-4', 'Cliente Prueba 4', '900000004'),
('55555555-5', 'Cliente Prueba 5', '900000005');

START TRANSACTION;

INSERT INTO pedido (
    id_cliente, codigo, cantidad,
    modalidad, estado, tipo
)
VALUES (
    1, 'PED-0001', 2,
    'LOCAL', 'RECIBIDO', 'HAMBURGUESA'
);

INSERT INTO hamburguesa (
    id_pedido, cantidad_carnes, combo
)
VALUES (
    LAST_INSERT_ID(), 2, TRUE
);

COMMIT;


SELECT
    p.codigo,
    c.nombre AS cliente,
    p.tipo,
    p.cantidad,
    p.modalidad,
    p.estado
FROM pedido p
INNER JOIN cliente c
    ON p.id_cliente = c.id_cliente;