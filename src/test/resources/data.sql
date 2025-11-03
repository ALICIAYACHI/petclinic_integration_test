-- ===============================
-- Datos iniciales para pruebas
-- ===============================

INSERT INTO types (id, name) VALUES (1, 'dog'), (2, 'cat');
INSERT INTO owners (id, first_name, last_name, address, city, telephone)
VALUES (1, 'George', 'Franklin', '110 W. Liberty St.', 'Madison', '6085551023');
INSERT INTO pets (id, name, birth_date, type_id, owner_id)
VALUES (1, 'Leo', '2000-09-07', 1, 1);

