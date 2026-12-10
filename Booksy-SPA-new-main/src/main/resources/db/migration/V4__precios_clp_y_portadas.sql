-- Precios de venta en CLP del catálogo de demostración.
-- Los detectives salvajes y Bonsái recuperan los precios del catálogo original.
-- Los demás títulos usan importes de demostración en pesos enteros.
WITH catalogo(isbn, titulo, precio_inicial, precio_clp, portada) AS (
  VALUES
    ('978-8433966636', 'Los detectives salvajes', 25.5, 8000, '/assets/detectives salvajes.jpeg'),
    ('978-8401020438', 'La casa de los espíritus', 18.9, 18900, '/assets/la-casa-de-los-espiritus.jpg'),
    ('978-9561113066', 'Desolación', 12, 12000, '/assets/desolacion.jpg'),
    ('978-8420658428', 'Veinte poemas de amor y una canción desesperada', 10.5, 10500, '/assets/veinte-poemas.jpg'),
    ('978-9562391098', 'Poemas y antipoemas', 15, 15000, '/assets/poemas-y-antipoemas.jpg'),
    ('978-8432219504', 'Tengo miedo torero', 16.5, 16500, '/assets/tengo-miedo-torero.jpg'),
    ('978-9561211366', 'Papelucho', 8.5, 8500, '/assets/papelucho.jpg'),
    ('978-9562472629', 'Mala onda', 14, 14000, '/assets/mala-onda.jpg'),
    ('978-8433971364', 'Bonsái', 11.9, 9000, '/assets/bonsai.jpg'),
    ('978-8420427840', 'La Reina Isabel cantaba rancheras', 13.5, 13500, '/assets/reina-isabel.jpg')
)
UPDATE libros
SET precio = CASE WHEN libros.precio = catalogo.precio_inicial
                  THEN catalogo.precio_clp ELSE libros.precio END,
    imagen = CASE WHEN trim(coalesce(libros.imagen, '')) = ''
                  THEN catalogo.portada ELSE libros.imagen END
FROM catalogo
WHERE libros.isbn = catalogo.isbn AND libros.titulo = catalogo.titulo;
