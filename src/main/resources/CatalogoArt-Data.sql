USE arte;

-- ============================================================
-- Datos de prueba para la base de datos: arte
-- Compatible con ScriptSQL-CatalogoArt.sql y los modelos Java
-- ============================================================

-- 1. Técnicas
INSERT INTO Tecnicas (id_tecnica, nombre_tecnica, descripcion_tecnica) VALUES
                                                                           (1, 'Óleo sobre lienzo', 'Pintura al óleo aplicada sobre bastidor de lino o algodón.'),
                                                                           (2, 'Acrílico mixto', 'Técnica mixta con pintura acrílica, pastas de textura y pigmentos.'),
                                                                           (3, 'Escultura en cerámica', 'Modelado manual y cocción a alta temperatura con esmalte artesanal.'),
                                                                           (4, 'Grabado en linóleo', 'Estampación artesanal sobre papel de algodón mediante matriz tallada.'),
                                                                           (5, 'Acuarela', 'Pintura transparente a base de agua sobre papel prensado en frío.');

-- 2. Colecciones
INSERT INTO Colecciones (id_coleccion, nombre_coleccion, descripcion_coleccion, activa) VALUES
                                                                                            (1, 'Desierto y Luz', 'Obras inspiradas en los paisajes áridos y atardeceres del noroeste.', TRUE),
                                                                                            (2, 'Formas Orgánicas', 'Exploración escultórica y pictórica de la naturaleza en movimiento.', TRUE),
                                                                                            (3, 'Trazos Urbanos', 'Serie contemporánea sobre arquitectura y vida cotidiana.', TRUE),
                                                                                            (4, 'Archivo Inicial', 'Primeras piezas de estudio y experimentación del taller.', FALSE);

-- 3. Materiales
INSERT INTO Materiales (id_material, nombre_material, descripcion_material) VALUES
                                                                                (1, 'Lienzo de lino', 'Tela natural de lino montada en bastidor de madera.'),
                                                                                (2, 'Óleo profesional', 'Pigmentos aglutinados en aceite de linaza.'),
                                                                                (3, 'Acrílico', 'Pintura acrílica de alta pigmentación.'),
                                                                                (4, 'Barro gres', 'Arcilla cerámica de alta temperatura.'),
                                                                                (5, 'Papel algodón 300g', 'Papel libre de ácido para acuarela y grabado.'),
                                                                                (6, 'Barniz dammar', 'Barniz protector final para piezas al óleo.');

-- 4. Usuarios (contraseña de ejemplo para todos: "admin123" usando SHA2-256)
INSERT INTO Usuarios (id_usuario, nombre, username, password_hash, rol, activo) VALUES
                                                                                    (1, 'Ana Sofía Mendoza', 'amendoza', SHA2('admin123', 256), 'Administrador', TRUE),
                                                                                    (2, 'Carlos Eduardo Ruiz', 'cruiz', SHA2('admin123', 256), 'Colaborador', TRUE),
                                                                                    (3, 'Lucía Herrera', 'lherrera', SHA2('admin123', 256), 'Colaborador', FALSE);

-- 5. Clientes
INSERT INTO Clientes (id_cliente, nombre_cliente, tipo_cliente, telefono_cliente, correo_cliente) VALUES
                                                                                                      (1, 'Galería Horizonte', 'Galería', '6621457890', 'contacto@galeriahorizonte.mx'),
                                                                                                      (2, 'Mariana Valenzuela', 'Cliente', '6622984512', 'mariana.valenzuela@correo.com'),
                                                                                                      (3, 'Boutique Casa Tierra', 'Boutique', '6623112233', 'compras@casatierra.mx'),
                                                                                                      (4, 'Roberto Salazar', 'Fotógrafo', '6624889900', 'rsalazar@estudiofoto.mx'),
                                                                                                      (5, 'Centro Cultural del Norte', 'Otro', '6625001122', 'curaduria@ccnorte.org');

-- 6. Piezas (cubre todos los estados definidos en Pieza.ESTADOS)
INSERT INTO Piezas (id_pieza, id_coleccion, id_tecnica, nombre_pieza, tipo, concepto, medidas, precio, estado, ubicacion_actual, visible_publico, fecha_creacion) VALUES
                                                                                                                                                                      (1, 1, 1, 'Horizonte de Sonora', 'Pintura', 'Luz cálida de la tarde sobre el valle desértico.', '100x80 cm', 18500.00, 'En exhibición', 'Sala Principal', TRUE, '2026-02-10'),
                                                                                                                                                                      (2, 1, 5, 'Saguaro en Bruma', 'Pintura', 'Estudio atmosférico al amanecer.', '50x70 cm', 6200.00, 'En taller', 'Taller Norte', TRUE, '2026-03-15'),
                                                                                                                                                                      (3, 2, 3, 'Vasija Viento', 'Escultura', 'Curvas orgánicas inspiradas en la erosión.', '35x25x25 cm', 9400.00, 'Prestada', 'Préstamo - Galería Horizonte', TRUE, '2026-04-02'),
                                                                                                                                                                      (4, 3, 2, 'Geometría Nocturna', 'Pintura', 'Contrastes arquitectónicos bajo luz artificial.', '120x90 cm', 22000.00, 'Prestada', 'Préstamo - Centro Cultural del Norte', TRUE, '2026-05-18'),
                                                                                                                                                                      (5, 1, 1, 'Ocaso Cobre', 'Pintura', 'Tonos cobrizos y ocres sobre horizonte abierto.', '90x70 cm', 15000.00, 'Vendida', 'Vendida', FALSE, '2026-01-22'),
                                                                                                                                                                      (6, 3, 4, 'Esquina Sur', 'Grabado', 'Edición limitada sobre vida urbana.', '40x50 cm', 4500.00, 'Vendida', 'Vendida', FALSE, '2026-06-05'),
                                                                                                                                                                      (7, 2, 3, 'Raíz Silenciosa', 'Escultura', 'Pieza orgánica en proceso de esmaltado.', '40x30x28 cm', 11000.00, 'En proceso', 'Taller Cerámica', FALSE, '2026-10-12'),
                                                                                                                                                                      (8, 2, 2, 'Marea Interior', 'Pintura', 'Restauración menor de capa pictórica.', '80x80 cm', 13200.00, 'En reparación', 'Área de Restauración', FALSE, '2025-11-30'),
                                                                                                                                                                      (9, 4, 5, 'Boceto I', 'Pintura', 'Estudio preliminar de color.', '30x40 cm', 2800.00, 'Archivada', 'Bodega', FALSE, '2024-08-14'),
                                                                                                                                                                      (10, 1, 1, 'Sendero de Arena', 'Pintura', 'Texturas minerales y tonos tierra.', '110x85 cm', 19800.00, 'En exhibición', 'Galería Interna', TRUE, '2026-09-20');

-- 7. Materiales por pieza
INSERT INTO Piezas_Material (id_pieza, id_material, cantidad_aprox) VALUES
                                                                        (1, 1, '1 bastidor 100x80'),
                                                                        (1, 2, '120 ml aprox.'),
                                                                        (1, 6, '50 ml'),
                                                                        (2, 5, '1 pliego 50x70'),
                                                                        (3, 4, '4.5 kg'),
                                                                        (4, 1, '1 bastidor 120x90'),
                                                                        (4, 3, '200 ml aprox.'),
                                                                        (5, 1, '1 bastidor 90x70'),
                                                                        (5, 2, '100 ml aprox.'),
                                                                        (6, 5, '1 pliego 40x50');

-- 8. Fotografías
INSERT INTO Fotografias (id_fotografia, id_pieza, url_imagen, es_principal) VALUES
                                                                                (1, 1, 'imagenes/horizonte_sonora_principal.jpg', TRUE),
                                                                                (2, 1, 'imagenes/horizonte_sonora_detalle.jpg', FALSE),
                                                                                (3, 2, 'imagenes/saguaro_bruma.jpg', TRUE),
                                                                                (4, 3, 'imagenes/vasija_viento.jpg', TRUE),
                                                                                (5, 4, 'imagenes/geometria_nocturna.jpg', TRUE),
                                                                                (6, 10, 'imagenes/sendero_arena.jpg', TRUE);

-- 9. Historial de movimientos
INSERT INTO Historial_Movimientos (id_historial, id_pieza, id_usuario, estado_anterior, estado_nuevo, ubicacion_anterior, ubicacion_nueva, fecha_movimiento) VALUES
                                                                                                                                                                 (1, 1, 1, 'En taller', 'En exhibición', 'Taller Norte', 'Sala Principal', '2026-02-20 10:30:00'),
                                                                                                                                                                 (2, 3, 1, 'En exhibición', 'Prestada', 'Sala Principal', 'Préstamo - Galería Horizonte', '2026-11-20 11:00:00'),
                                                                                                                                                                 (3, 4, 2, 'En taller', 'Prestada', 'Taller Norte', 'Préstamo - Centro Cultural del Norte', '2026-10-15 09:45:00'),
                                                                                                                                                                 (4, 5, 1, 'En exhibición', 'Vendida', 'Sala Principal', 'Vendida', '2026-11-05 16:20:00'),
                                                                                                                                                                 (5, 6, 2, 'En taller', 'Vendida', 'Taller Norte', 'Vendida', '2026-11-28 13:15:00'),
                                                                                                                                                                 (6, 2, 2, 'Prestada', 'En taller', 'Préstamo - Boutique Casa Tierra', 'Taller Norte', '2026-10-25 17:00:00');

-- 10. Ventas (id_pieza es UNIQUE en Ventas y las piezas tienen estado = 'Vendida')
INSERT INTO Ventas (id_venta, id_pieza, id_cliente, fecha_venta, precio_venta, metodo_pago) VALUES
                                                                                                (1, 5, 2, '2026-11-05 16:20:00', 14500.00, 'Transferencia'),
                                                                                                (2, 6, 3, '2026-11-28 13:15:00', 4500.00, 'Tarjeta');

-- 11. Préstamos (incluye Activo, Vencido y Devuelto)
INSERT INTO Prestamos (id_prestamo, id_pieza, id_cliente, fecha_prestamo, fecha_devolucion_estimada, fecha_devolucion_real, estado_prestamo) VALUES
                                                                                                                                                 (1, 3, 1, '2026-11-20', '2026-12-20', NULL, 'Activo'),
                                                                                                                                                 (2, 4, 5, '2026-10-15', '2026-11-15', NULL, 'Vencido'),
                                                                                                                                                 (3, 2, 3, '2026-09-10', '2026-10-10', '2026-10-08', 'Devuelto');

-- 12. Solicitudes de interés
INSERT INTO Solicitudes_Interes (id_solicitud, id_pieza, nombre_interesado, correo_interesado, telefono_interesado, mensaje, fecha_solicitud, atendido) VALUES
                                                                                                                                                            (1, 1, 'Fernanda López', 'fernanda.lopez@correo.com', '6621114455', 'Me interesa conocer disponibilidad y envío a CDMX.', '2026-11-29 12:10:00', FALSE),
                                                                                                                                                   (2, 10, 'Eduardo Castro', 'ecastro@arquitectura.mx', '6629998877', '¿Es posible agendar una visita para ver la obra en persona?', '2026-11-25 18:40:00', TRUE);

INSERT INTO usuarios (nombre, username, password_hash, rol, activo) VALUE
                            ('Admin','UriAdmin',  SHA2('uri123', 256), 'Administrador', true);

INSERT INTO usuarios (nombre, username, password_hash, rol, activo) VALUE
    ('Colaborador','UriColab',  SHA2('uri123', 256), 'Colaborador', true);
