-- Doce artículos activos ordenados por clave y dos inactivos.
INSERT INTO articulo (
    clave, nombre, marca, fechasalida, tipo, precio, existencia, requisitoshw,
    requisitossw, descripcion, imagen, bajalogica
)
SELECT clave, nombre, marca, fecha, tipo, 350.50, 8, '4 GB RAM', 'Linux',
       'Dato ficticio de integración', clave, baja
FROM (VALUES
    ('QA00001', 'Editor Alfa',                   'Marca QA', DATE '2024-02-29', 'Edición',  0),
    ('QA00002', 'Café & Diseño 50%_Pro',         'Marca QA', DATE '2025-12-31', 'Edición',  0),
    ('QA00003', 'Editor Beta',                   'Marca QB', DATE '2026-01-01', 'Edición',  0),
    ('QA00004', 'Editor Biblioteca',            'Marca QA', DATE '2026-01-01', 'Utilidad', 0),
    ('QA00005', 'Planificador',                 'Marca QB', DATE '2026-01-01', 'Utilidad', 0),
    ('QA00006', 'Inventario',                   'Marca QA', DATE '2026-01-01', 'Gestión',  0),
    ('QA00007', 'Conversor',                    'Marca QB', DATE '2026-01-01', 'Utilidad', 0),
    ('QA00008', 'Agenda',                       'Marca QA', DATE '2026-01-01', 'Gestión',  0),
    ('QA00009', 'Atlas',                        'Marca QC', DATE '2026-01-01', 'Gestión',  0),
    ('QA00010', 'Editor Gamma',                 'Marca QA', DATE '2026-01-01', 'Edición',  0),
    ('QA00011', 'Grabador',                     'Marca QC', DATE '2026-01-01', 'Utilidad', 0),
    ('QA00012', 'Kit de Jules d''Aubry',        'Marca QC', DATE '2026-01-01', 'Utilidad', 0),
    ('QA00013', 'Editor Alfa retirado',         'Marca QA', DATE '2026-01-01', 'Edición',  1),
    ('QA00014', 'Producto archivable',          'Archivo',  DATE '2026-01-01', 'Archivo',  1)
) AS fixture(clave, nombre, marca, fecha, tipo, baja);
