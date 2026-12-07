USE thespot;

-- Ejecutar con la aplicación ya iniciada (los 6 usuarios de prueba se crean al arrancar mediante DatosIniciales).
INSERT INTO categorias (nombre, descripcion, total_lugares)
SELECT 'Restaurante', 'Lugares para comer: comida regional, mariscos, tacos y más.', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Restaurante');

INSERT INTO categorias (nombre, descripcion, total_lugares)
SELECT 'Cafetería', 'Cafés para trabajar, estudiar o platicar.', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Cafetería');

INSERT INTO categorias (nombre, descripcion, total_lugares)
SELECT 'Parque', 'Espacios al aire libre para caminar, correr o pasar la tarde.', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Parque');

INSERT INTO categorias (nombre, descripcion, total_lugares)
SELECT 'Museo', 'Museos y centros culturales con exposiciones.', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Museo');

INSERT INTO categorias (nombre, descripcion, total_lugares)
SELECT 'Bar', 'Bares y cervecerías para salir en la noche.', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Bar');

-- ==========================================
-- LUGARES 
-- ==========================================
INSERT INTO lugares (nombre, categoria_id, direccion, descripcion, horario, telefono, precio_minimo, precio_maximo, imagen, imagen_public_id) VALUES
('AOME',                       (SELECT id FROM categorias WHERE nombre = 'Cafetería'),   'C. Veracruz 1050, Norte, Cajeme, 85840 Cdad. Obregón, Son.',        'Un lugar elegante y acogedor, ideal para disfrutar de diferentes opciones gastronómicas. Café de especialidad, repostería y desayunos todo el día.', 'Lun-Dom 8:00-22:00',  '644 555 0101', 60,   200,  'https://res.cloudinary.com/zz7qifxh/image/upload/v1796607807/thespot/lugares-demo/aome.jpg',                 'thespot/lugares-demo/aome'),
('Museo Sonora',               (SELECT id FROM categorias WHERE nombre = 'Museo'),       'Av. Sonora 120, Centro, 85000 Cdad. Obregón, Son.',                 'Recorrido por la historia y el arte de la región, con salas de exposiciones temporales y talleres para toda la familia.',                                 'Mar-Dom 9:00-18:00',  '644 555 0102', 0,    80,   'https://res.cloudinary.com/zz7qifxh/image/upload/v1796607811/thespot/lugares-demo/museo-sonora.jpg',         'thespot/lugares-demo/museo-sonora'),
('Los Pioneros',               (SELECT id FROM categorias WHERE nombre = 'Parque'),      'Blvd. Ramón Corral y Calle Náinari, Centro, 85000 Cdad. Obregón, Son.', 'Parque con áreas verdes, andadores y juegos infantiles. Perfecto para caminar, hacer ejercicio o pasar la tarde en familia.',                           'Lun-Dom 6:00-21:00',  NULL,           NULL, NULL, 'https://res.cloudinary.com/zz7qifxh/image/upload/v1796607813/thespot/lugares-demo/los-pioneros.jpg',         'thespot/lugares-demo/los-pioneros'),
('La Cantera',                 (SELECT id FROM categorias WHERE nombre = 'Restaurante'), 'Calle Hidalgo 340, Centro, 85000 Cdad. Obregón, Son.',              'Cocina sonorense con carne asada, machaca y tortillas de harina hechas al momento. Terraza con música en vivo los fines de semana.',                      'Mar-Dom 13:00-23:00', '644 555 0104', 150,  350,  'https://res.cloudinary.com/zz7qifxh/image/upload/v1796607816/thespot/lugares-demo/la-cantera.jpg',           'thespot/lugares-demo/la-cantera'),
('El Faro',                    (SELECT id FROM categorias WHERE nombre = 'Bar'),         'Calle Guerrero 215, Centro, 85000 Cdad. Obregón, Son.',             'Bar con coctelería de autor, cervezas artesanales y botanas para compartir. Ambiente tranquilo para platicar.',                                           'Mié-Sáb 18:00-02:00', '644 555 0105', 80,   220,  'https://res.cloudinary.com/zz7qifxh/image/upload/v1796607938/thespot/lugares-demo/el-faro.jpg',              'thespot/lugares-demo/el-faro'),
('Tacos El Güero',             (SELECT id FROM categorias WHERE nombre = 'Restaurante'), 'Calle Hidalgo 214, Centro',                                         'Taquería de carne asada y tripitas, abierta en la noche.',                                                                                               'Mar-Dom 18:00-01:00', '644 555 0106', 50,   150,  'https://res.cloudinary.com/zz7qifxh/image/upload/v1796608378/thespot/lugares/aiejgloq13zrptyeex9u.jpg',      'thespot/lugares/aiejgloq13zrptyeex9u'),
('Mariscos La Ballena',        (SELECT id FROM categorias WHERE nombre = 'Restaurante'), 'Blvd. Rodríguez 1180, Col. Pitic',                                  'Cócteles, aguachiles y tostadas de mariscos.',                                                                                                          'Lun-Dom 10:00-18:00', '644 555 0107', 120,  300,  'https://res.cloudinary.com/zz7qifxh/image/upload/v1796608399/thespot/lugares/kxy7ebdwwfdnmb7anqcr.jpg',      'thespot/lugares/kxy7ebdwwfdnmb7anqcr'),
('Café Desierto',              (SELECT id FROM categorias WHERE nombre = 'Cafetería'),   'Av. Universidad 58, Centro Norte',                                  'Café de especialidad con espacio para estudiar.',                                                                                                        'Lun-Sáb 7:30-21:00',  '644 555 0108', 50,   160,  'https://res.cloudinary.com/zz7qifxh/image/upload/v1796608415/thespot/lugares/l8qhowf29w6z1gr28tcs.jpg',      'thespot/lugares/l8qhowf29w6z1gr28tcs'),
('La Tostadora',               (SELECT id FROM categorias WHERE nombre = 'Cafetería'),   'Calle Juárez 402, Col. Modelo',                                     'Cafetería pequeña con pan dulce hecho en casa.',                                                                                                        'Lun-Sáb 7:00-20:00',  '644 555 0109', 45,   140,  'https://res.cloudinary.com/zz7qifxh/image/upload/v1796608435/thespot/lugares/t6pwj9jl3ldx6aiat2ts.jpg',      'thespot/lugares/t6pwj9jl3ldx6aiat2ts'),
('Parque Las Palmas',          (SELECT id FROM categorias WHERE nombre = 'Parque'),      'Av. Las Palmas s/n, Col. Las Palmas',                               'Parque con pista para correr y áreas verdes.',                                                                                                          'Lun-Dom 6:00-22:00',  NULL,           NULL, NULL, 'https://res.cloudinary.com/zz7qifxh/image/upload/v1796608447/thespot/lugares/sem7brxgmi1ybej08918.jpg',      'thespot/lugares/sem7brxgmi1ybej08918'),
('Museo de Historia Regional', (SELECT id FROM categorias WHERE nombre = 'Museo'),       'Calle Serdán 30, Centro',                                           'Exposiciones sobre la historia de la región.',                                                                                                          'Mar-Dom 9:00-17:00',  '644 555 0110', 0,    60,   'https://res.cloudinary.com/zz7qifxh/image/upload/v1796608458/thespot/lugares/izgrs9kytqxhgihzrutv.jpg',      'thespot/lugares/izgrs9kytqxhgihzrutv'),
('Cervecería Sahuaro',         (SELECT id FROM categorias WHERE nombre = 'Bar'),         'Blvd. Kino 905, Col. Lomas',                                        'Cerveza artesanal y música en vivo.',                                                                                                                   'Jue-Dom 17:00-02:00', '644 555 0111', 90,   250,  'https://res.cloudinary.com/zz7qifxh/image/upload/v1796608467/thespot/lugares/fx8lytzy8ljsdfbqoxgx.jpg',      'thespot/lugares/fx8lytzy8ljsdfbqoxgx');

-- ==========================================
-- RESEÑAS 
-- ==========================================
INSERT INTO resenas (fecha, autor_id, lugar_id, calificacion, texto, imagen, estado) VALUES
-- Reseñas de regiiniita y Yisus0714
(CURDATE() - INTERVAL 12 DAY, (SELECT id FROM usuarios WHERE username = 'regiiniita'), (SELECT id FROM lugares WHERE nombre = 'AOME'),                       5, 'Un lugar elegante e impresionante, ideal para disfrutar de diferentes opciones gastronómicas. El espacio es sofisticado y cuenta con una decoración impecable.', NULL, 'PUBLICADA'),
(CURDATE() - INTERVAL 7 DAY,  (SELECT id FROM usuarios WHERE username = 'Yisus0714'),  (SELECT id FROM lugares WHERE nombre = 'AOME'),                       4, 'El café de especialidad está muy bueno y el ambiente es tranquilo. Los precios son algo elevados, pero vale la pena.', NULL, 'PUBLICADA'),
(CURDATE() - INTERVAL 20 DAY, (SELECT id FROM usuarios WHERE username = 'regiiniita'), (SELECT id FROM lugares WHERE nombre = 'Museo Sonora'),               5, 'Las salas están muy bien cuidadas y el taller para niños fue lo mejor. Muy recomendable para ir en familia.', NULL, 'PUBLICADA'),
(CURDATE() - INTERVAL 3 DAY,  (SELECT id FROM usuarios WHERE username = 'Yisus0714'),  (SELECT id FROM lugares WHERE nombre = 'Museo Sonora'),               4, 'Buena exposición temporal; las visitas guiadas ayudan mucho a entender el contexto.', NULL, 'PUBLICADA'),
(CURDATE() - INTERVAL 15 DAY, (SELECT id FROM usuarios WHERE username = 'regiiniita'), (SELECT id FROM lugares WHERE nombre = 'Los Pioneros'),               4, 'Muy buen parque para caminar por la tarde. Faltan algunas bancas, pero las áreas verdes están limpias.', NULL, 'PUBLICADA'),
(CURDATE() - INTERVAL 9 DAY,  (SELECT id FROM usuarios WHERE username = 'Yisus0714'),  (SELECT id FROM lugares WHERE nombre = 'La Cantera'),                 5, 'La machaca con tortillas de harina recién hechas es de lo mejor que he probado. La terraza con música en vivo es un plus.', NULL, 'PUBLICADA'),
(CURDATE() - INTERVAL 5 DAY,  (SELECT id FROM usuarios WHERE username = 'regiiniita'), (SELECT id FROM lugares WHERE nombre = 'El Faro'),                    3, 'Buena coctelería y ambiente para platicar, aunque el servicio fue lento el sábado.', NULL, 'PUBLICADA'),
(CURDATE(),                   (SELECT id FROM usuarios WHERE username = 'regiiniita'), (SELECT id FROM lugares WHERE nombre = 'Tacos El Güero'),             5, 'Los mejores tacos de asada, la salsa de la casa está buenísima.', NULL, 'PUBLICADA'),
(CURDATE(),                   (SELECT id FROM usuarios WHERE username = 'Yisus0714'),  (SELECT id FROM lugares WHERE nombre = 'Tacos El Güero'),             4, 'Muy buenos y rápidos. En la noche se llena.', NULL, 'PUBLICADA'),
(CURDATE(),                   (SELECT id FROM usuarios WHERE username = 'Yisus0714'),  (SELECT id FROM lugares WHERE nombre = 'Mariscos La Ballena'),        5, 'El aguachile negro es espectacular.', NULL, 'PUBLICADA'),
(CURDATE() - INTERVAL 20 DAY, (SELECT id FROM usuarios WHERE username = 'regiiniita'), (SELECT id FROM lugares WHERE nombre = 'Mariscos La Ballena'),        4, 'Buenas porciones, un poco caro.', NULL, 'PUBLICADA'),
(CURDATE(),                   (SELECT id FROM usuarios WHERE username = 'regiiniita'), (SELECT id FROM lugares WHERE nombre = 'Café Desierto'),              5, 'Ideal para estudiar, buen wifi y el latte muy rico.', NULL, 'PUBLICADA'),
(CURDATE() - INTERVAL 5 DAY,  (SELECT id FROM usuarios WHERE username = 'Yisus0714'),  (SELECT id FROM lugares WHERE nombre = 'Café Desierto'),              3, 'El café bien, los postres caros.', NULL, 'PUBLICADA'),
(CURDATE() - INTERVAL 3 DAY,  (SELECT id FROM usuarios WHERE username = 'Yisus0714'),  (SELECT id FROM lugares WHERE nombre = 'La Tostadora'),               4, 'Las conchas recién hechas son lo mejor.', NULL, 'PUBLICADA'),
(CURDATE() - INTERVAL 12 DAY, (SELECT id FROM usuarios WHERE username = 'regiiniita'), (SELECT id FROM lugares WHERE nombre = 'Parque Las Palmas'),          5, 'Muy limpio y con mucha sombra.', NULL, 'PUBLICADA'),
(CURDATE() - INTERVAL 30 DAY, (SELECT id FROM usuarios WHERE username = 'Yisus0714'),  (SELECT id FROM lugares WHERE nombre = 'Museo de Historia Regional'), 4, 'Interesante y económico.', NULL, 'PUBLICADA'),
(CURDATE() - INTERVAL 2 DAY,  (SELECT id FROM usuarios WHERE username = 'regiiniita'), (SELECT id FROM lugares WHERE nombre = 'Cervecería Sahuaro'),         5, 'La IPA de la casa está excelente.', NULL, 'PUBLICADA'),

-- Reseñas de mariana_o (las ven regiiniita y martin_b)
(CURDATE() - INTERVAL 1 DAY,  (SELECT id FROM usuarios WHERE username = 'mariana_o'),  (SELECT id FROM lugares WHERE nombre = 'La Tostadora'),               5, 'El rol de canela con café americano es mi combo favorito para empezar la mañana.', NULL, 'PUBLICADA'),
(CURDATE() - INTERVAL 4 DAY,  (SELECT id FROM usuarios WHERE username = 'mariana_o'),  (SELECT id FROM lugares WHERE nombre = 'AOME'),                       5, 'Perfecto para desayunar con amigas, los chilaquiles verdes están increíbles.', NULL, 'PUBLICADA'),
(CURDATE() - INTERVAL 10 DAY, (SELECT id FROM usuarios WHERE username = 'mariana_o'),  (SELECT id FROM lugares WHERE nombre = 'Parque Las Palmas'),          4, 'Excelente para salir a trotar temprano, ambiente súper seguro.', NULL, 'PUBLICADA'),
(CURDATE() - INTERVAL 14 DAY, (SELECT id FROM usuarios WHERE username = 'mariana_o'),  (SELECT id FROM lugares WHERE nombre = 'Museo de Historia Regional'), 5, 'Me encantó la sala de fotografía antigua, muy recomendada la visita.', NULL, 'PUBLICADA'),

-- Reseñas de martin_b (NO las ve regiiniita en su feed de seguidos, pero SÍ las ven Yisus0714 y mariana_o)
(CURDATE() - INTERVAL 1 DAY,  (SELECT id FROM usuarios WHERE username = 'martin_b'),   (SELECT id FROM lugares WHERE nombre = 'Cervecería Sahuaro'),         5, 'Excelente selección de cervezas locales y las alitas acompañan muy bien.', NULL, 'PUBLICADA'),
(CURDATE() - INTERVAL 6 DAY,  (SELECT id FROM usuarios WHERE username = 'martin_b'),   (SELECT id FROM lugares WHERE nombre = 'La Cantera'),                 4, 'Muy buena atención y cortes al término exacto. Recomendado ir con reservación.', NULL, 'PUBLICADA'),
(CURDATE() - INTERVAL 11 DAY, (SELECT id FROM usuarios WHERE username = 'martin_b'),   (SELECT id FROM lugares WHERE nombre = 'El Faro'),                    4, 'Buena música y tragos bien preparados, ideal para el viernes por la noche.', NULL, 'PUBLICADA');

-- ==========================================
-- REPORTES
-- ==========================================
INSERT INTO reportes (fecha, reportante_id, resena_id, motivo, comentario, estado) VALUES
(CURDATE(),                   (SELECT id FROM usuarios WHERE username = 'regiiniita'), (SELECT id FROM resenas WHERE texto = 'El café bien, los postres caros.'), 'Información falsa', 'Los precios que menciona no son los del menú.', 'PENDIENTE'),
(CURDATE() - INTERVAL 1 DAY,  (SELECT id FROM usuarios WHERE username = 'rams3s'),     (SELECT id FROM resenas WHERE texto = 'El café bien, los postres caros.'), 'Spam', 'Parece publicidad de otra cafetería.', 'PENDIENTE'),
(CURDATE() - INTERVAL 2 DAY,  (SELECT id FROM usuarios WHERE username = 'Yisus0714'),  (SELECT id FROM resenas WHERE texto = 'Buenas porciones, un poco caro.'), 'Contenido ofensivo', 'Lenguaje inapropiado hacia el personal.', 'PENDIENTE'),
(CURDATE() - INTERVAL 6 DAY,  (SELECT id FROM usuarios WHERE username = 'regiiniita'), (SELECT id FROM resenas WHERE texto = 'Interesante y económico.'), 'Spam', 'Reporte por error.', 'DESCARTADO'),
(CURDATE() - INTERVAL 8 DAY,  (SELECT id FROM usuarios WHERE username = 'Yisus0714'),  (SELECT id FROM resenas WHERE texto = 'La IPA de la casa está excelente.'), 'Información falsa', 'El lugar no vende esa cerveza.', 'REVISADO');

-- ==========================================
-- SEGUIMIENTOS ENTRE USUARIOS
-- ==========================================
INSERT INTO seguimientos (seguidor_id, seguido_id, fecha_seguimiento) VALUES
-- Regina sigue a Jesús y a Mariana (no sigue a Martín, para notar la diferencia en el feed)
((SELECT id FROM usuarios WHERE username = 'regiiniita'), (SELECT id FROM usuarios WHERE username = 'Yisus0714'),  NOW() - INTERVAL 15 DAY),
((SELECT id FROM usuarios WHERE username = 'regiiniita'), (SELECT id FROM usuarios WHERE username = 'mariana_o'),  NOW() - INTERVAL 12 DAY),

-- Martín sigue a Jesús y a Mariana
((SELECT id FROM usuarios WHERE username = 'martin_b'),   (SELECT id FROM usuarios WHERE username = 'Yisus0714'),  NOW() - INTERVAL 11 DAY),
((SELECT id FROM usuarios WHERE username = 'martin_b'),   (SELECT id FROM usuarios WHERE username = 'mariana_o'),  NOW() - INTERVAL 9 DAY),

-- Jesús sigue a Regina y a Martín
((SELECT id FROM usuarios WHERE username = 'Yisus0714'),  (SELECT id FROM usuarios WHERE username = 'regiiniita'), NOW() - INTERVAL 14 DAY),
((SELECT id FROM usuarios WHERE username = 'Yisus0714'),  (SELECT id FROM usuarios WHERE username = 'martin_b'),   NOW() - INTERVAL 7 DAY),

-- Mariana sigue a Regina y a Martín
((SELECT id FROM usuarios WHERE username = 'mariana_o'),  (SELECT id FROM usuarios WHERE username = 'regiiniita'), NOW() - INTERVAL 10 DAY),
((SELECT id FROM usuarios WHERE username = 'mariana_o'),  (SELECT id FROM usuarios WHERE username = 'martin_b'),   NOW() - INTERVAL 6 DAY);

-- ==========================================
-- PERFILES COMPLETOS Y FOTOS EN CLOUDINARY
-- ==========================================
SET SQL_SAFE_UPDATES = 0;

UPDATE usuarios SET
    nombre = 'Regina',
    apellidos = 'Jiménez',
    fecha_nacimiento = '2004-05-14',
    genero = 'Femenino',
    biografia = 'Amante del café de especialidad, los tacos de asada y descubrir rincones nuevos en la ciudad.',
    foto_perfil = 'https://res.cloudinary.com/zz7qifxh/image/upload/v1796611726/thespot/perfiles/vlzfksthou4dxut0d98f.jpg',
    foto_perfil_public_id = 'thespot/perfiles/vlzfksthou4dxut0d98f'
WHERE username = 'regiiniita';

UPDATE usuarios SET
    nombre = 'Jesús',
    apellidos = 'Martínez',
    fecha_nacimiento = '2003-07-14',
    genero = 'Masculino',
    biografia = 'Fan de los mariscos, la carne asada y los museos de historia. Siempre buscando dónde comer rico.',
    foto_perfil = 'https://res.cloudinary.com/zz7qifxh/image/upload/v1796611760/thespot/perfiles/a4eurgnslh1syv8y4x32.jpg',
    foto_perfil_public_id = 'thespot/perfiles/a4eurgnslh1syv8y4x32'
WHERE username = 'Yisus0714';

UPDATE usuarios SET
    nombre = 'Mariana',
    apellidos = 'Orduño',
    fecha_nacimiento = '2004-09-22',
    genero = 'Femenino',
    biografia = 'Desayunos bonitos, pan dulce recién horneado y caminatas por el parque al amanecer.',
    foto_perfil = 'https://res.cloudinary.com/zz7qifxh/image/upload/v1796611743/thespot/perfiles/fmc926ukhjmmdoyvkq1i.jpg',
    foto_perfil_public_id = 'thespot/perfiles/fmc926ukhjmmdoyvkq1i'
WHERE username = 'mariana_o';

UPDATE usuarios SET
    nombre = 'Martín',
    apellidos = 'Bernal',
    fecha_nacimiento = '2003-11-08',
    genero = 'Masculino',
    biografia = 'Cerveza artesanal, música en vivo los fines de semana y buenas recomendaciones locales.',
    foto_perfil = 'https://res.cloudinary.com/zz7qifxh/image/upload/v1796611671/thespot/perfiles/dme6xtxz6yrdf62roh1s.jpg',
    foto_perfil_public_id = 'thespot/perfiles/dme6xtxz6yrdf62roh1s'
WHERE username = 'martin_b';

UPDATE usuarios SET
    nombre = 'Ramsés',
    apellidos = 'López',
    fecha_nacimiento = '2004-03-30',
    genero = 'Masculino',
    biografia = 'Explorando lugares nuevos.'
WHERE username = 'rams3s';

-- ==========================================
-- ACTUALIZACIÓN DE CONTADORES
-- ==========================================
UPDATE categorias c
SET total_lugares = (SELECT COUNT(*) FROM lugares l WHERE l.categoria_id = c.id);
UPDATE usuarios u
SET total_resenas = (SELECT COUNT(*) FROM resenas r WHERE r.autor_id = u.id);

SET SQL_SAFE_UPDATES = 1;