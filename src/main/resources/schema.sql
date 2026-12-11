USE IntegradorJaviDani;

DROP TABLE IF EXISTS nota;
DROP TABLE IF EXISTS entrevista;
DROP TABLE IF EXISTS oferta;
DROP TABLE IF EXISTS contacto;
DROP TABLE IF EXISTS empresa;

CREATE TABLE empresa (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         nombre VARCHAR(150) NOT NULL,
                         sector VARCHAR(100),
                         web VARCHAR(255),
                         fecha_registro DATE
);

CREATE TABLE oferta (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        empresa_id BIGINT NOT NULL,
                        titulo VARCHAR(150) NOT NULL,
                        descripcion TEXT,
                        estado_candidatura VARCHAR(30) NOT NULL,
                        fecha DATE,
                        enlace VARCHAR(255),
                        salario DOUBLE,
                        CONSTRAINT fk_oferta_empresa FOREIGN KEY (empresa_id) REFERENCES empresa(id)
);

CREATE TABLE entrevista (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            oferta_id BIGINT NOT NULL,
                            fecha DATE NOT NULL,
                            tipo VARCHAR(50),
                            notas TEXT,
                            resultado VARCHAR(30),
                            CONSTRAINT fk_entrevista_oferta FOREIGN KEY (oferta_id) REFERENCES oferta(id)
);

CREATE TABLE contacto (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          empresa_id BIGINT NOT NULL,
                          nombre VARCHAR(150) NOT NULL,
                          cargo VARCHAR(100),
                          email VARCHAR(150),
                          telefono VARCHAR(50),
                          CONSTRAINT fk_contacto_empresa FOREIGN KEY (empresa_id) REFERENCES empresa(id)
);

CREATE TABLE nota (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                      oferta_id BIGINT NOT NULL,
                      contenido TEXT NOT NULL,
                      fecha_creacion DATETIME NOT NULL,
                      CONSTRAINT fk_nota_oferta FOREIGN KEY (oferta_id) REFERENCES oferta(id)
);

INSERT INTO empresa (id, nombre, sector, web, fecha_registro) VALUES
                                                                  (1, 'Indra Sistemas', 'Consultoría IT', 'https://www.indracompany.com', '2026-01-15'),
                                                                  (2, 'Accenture España', 'Consultoría y Tecnología', 'https://www.accenture.com/es-es', '2026-02-03'),
                                                                  (3, 'NTT DATA Europe & LATAM', 'Servicios TI', 'https://es.nttdata.com', '2026-02-18'),
                                                                  (4, 'Capgemini España', 'Transformación Digital', 'https://www.capgemini.com/es-es', '2026-03-05'),
                                                                  (5, 'Telefónica Tech', 'Ciberseguridad y Cloud', 'https://telefonicatech.com', '2026-04-12'),
                                                                  (6, 'Sopra Steria', 'Ingeniería y Software', 'https://www.soprasteria.es', '2026-05-20'),
                                                                  (7, 'Ayesa', 'Tecnología y Consultoría', 'https://www.ayesa.com', '2026-06-08'),
                                                                  (8, 'Viewnext', 'Desarrollo de Software', 'https://www.viewnext.com', '2026-07-14'),
                                                                  (9, 'Minsait', 'Soluciones Digitales', 'https://www.minsait.com', '2026-09-02'),
                                                                  (10, 'Globant España', 'Ingeniería Digital', 'https://www.globant.com/es', '2026-10-19');