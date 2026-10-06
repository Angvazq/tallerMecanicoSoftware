-- Preserves the 15 MB image limit in MySQL; TINYBLOB is insufficient.
ALTER TABLE talleres MODIFY foto LONGBLOB NOT NULL;
ALTER TABLE clientes MODIFY photo_data LONGBLOB NOT NULL;
