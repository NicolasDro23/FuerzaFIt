git init
git branch -M principal
git add .
git commit -m "feat: sube proyecto FuerzaFit desde pendrive"
git remote add origin https://github.com/NicolasDro23/FuerzaFit.git
git push -u origin principalCREATE DATABASE IF NOT EXISTS fuerzafit
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE fuerzafit;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS plan_entrenamiento;
DROP TABLE IF EXISTS socio;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE socio (
    id_socio INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(15) NOT NULL UNIQUE,
    nombre_completo VARCHAR(120) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    telefono VARCHAR(20) NOT NULL
);

CREATE TABLE plan_entrenamiento (
    id_plan INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    id_socio INT NOT NULL,
    tipo_plan VARCHAR(20) NOT NULL,
    nombre_plan VARCHAR(120) NOT NULL,
    duracion_semanas INT NOT NULL,
    precio_base DECIMAL(10, 2) NOT NULL,
    estado VARCHAR(30) NOT NULL,
    sesiones_semanales INT NULL,
    zona_asignada VARCHAR(50) NULL,
    horas_seguimiento INT NULL,
    modalidad_control VARCHAR(50) NULL,
    dias_presenciales INT NULL,
    porcentaje_remoto INT NULL,
    CONSTRAINT fk_plan_entrenamiento_socio
        FOREIGN KEY (id_socio) REFERENCES socio(id_socio)
);

INSERT INTO socio (rut, nombre_completo, correo, telefono) VALUES
    ('18.452.310-9', 'Camila Rojas', 'camila.rojas@fuerzafit.cl', '981112233'),
    ('19.821.440-2', 'Matías Soto', 'matias.soto@fuerzafit.cl', '982223344'),
    ('17.309.812-5', 'Valentina Muñoz', 'valentina.munoz@fuerzafit.cl', '983334455');

INSERT INTO plan_entrenamiento (
    codigo, id_socio, tipo_plan, nombre_plan, duracion_semanas, precio_base, estado,
    sesiones_semanales, zona_asignada, horas_seguimiento, modalidad_control,
    dias_presenciales, porcentaje_remoto
) VALUES
    ('PLN-101', 1, 'PRESENCIAL', 'Fuerza Base', 12, 35000.00, 'Creado',
     4, 'Sala musculación', NULL, NULL, NULL, NULL),
    ('PLN-102', 2, 'ONLINE', 'Hipertrofia Casa', 8, 28000.00, 'En ejecución',
     NULL, NULL, 4, 'App móvil', NULL, NULL),
    ('PLN-103', 3, 'MIXTO', 'Acondicionamiento Total', 10, 42000.00, 'Creado',
     NULL, NULL, NULL, NULL, 2, 50);