CREATE TABLE lista (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(6) NOT NULL,
    titulo VARCHAR(255) NOT NULL,
    tipo VARCHAR(3) NOT NULL,
    CONSTRAINT uk_lista_codigo UNIQUE (codigo)
);

CREATE TABLE material (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(11) NOT NULL,
    descricao TEXT NOT NULL,
    CONSTRAINT uk_material_codigo UNIQUE (codigo)
);

CREATE TABLE lista_material (
    lista_id BIGINT NOT NULL,
    material_id BIGINT NOT NULL,
    quantidade INT NOT NULL,
    PRIMARY KEY (lista_id, material_id),
    FOREIGN KEY (lista_id) REFERENCES lista(id),
    FOREIGN KEY (material_id) REFERENCES material(id)
);