-- Se ejecuta solo la primera vez que arranca el contenedor de MySQL.

-- Práctica 4 (JPA): las tablas las crea Hibernate
CREATE DATABASE IF NOT EXISTS bodas_servicio;
CREATE USER IF NOT EXISTS 'bodas_dba'@'%' IDENTIFIED BY '321';
GRANT ALL PRIVILEGES ON bodas_servicio.* TO 'bodas_dba'@'%';

-- Práctica 5 (JDBC + DataSource): la tabla la creamos a mano porque no hay ORM
CREATE DATABASE IF NOT EXISTS compras;
CREATE USER IF NOT EXISTS 'compras'@'%' IDENTIFIED BY 'compras';
GRANT ALL PRIVILEGES ON compras.* TO 'compras'@'%';
CREATE TABLE IF NOT EXISTS compras.acceso (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  fecha_hora  DATETIME     NOT NULL,
  ip          VARCHAR(45)  NOT NULL,
  recurso     VARCHAR(500) NOT NULL,
  navegador   VARCHAR(500)
);

FLUSH PRIVILEGES;
