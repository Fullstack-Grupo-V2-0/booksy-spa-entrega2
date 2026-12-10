ALTER TABLE libros ADD COLUMN imagen TEXT;
ALTER TABLE libros ADD COLUMN stock INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0);

UPDATE libros
SET imagen = '/assets/detectives salvajes.jpeg', stock = 8
WHERE titulo = 'Los detectives salvajes';

UPDATE libros
SET imagen = '/assets/bonsai.jpg', stock = 9
WHERE titulo = 'Bonsái';