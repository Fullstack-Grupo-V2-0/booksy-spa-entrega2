-- Reponer seis títulos del catálogo de demostración que partieron sin stock.
-- Desolación y La Reina Isabel cantaba rancheras quedan como ejemplos agotados.
WITH reposicion(isbn, unidades) AS (
    VALUES
        ('978-8401020438', 6), -- La casa de los espíritus
        ('978-8420658428', 5), -- Veinte poemas de amor y una canción desesperada
        ('978-9562391098', 4), -- Poemas y antipoemas
        ('978-8432219504', 7), -- Tengo miedo torero
        ('978-9561211366', 8), -- Papelucho
        ('978-9562472629', 3)  -- Mala onda
)
UPDATE libros
SET stock = reposicion.unidades
FROM reposicion
WHERE libros.isbn = reposicion.isbn AND libros.stock = 0;
