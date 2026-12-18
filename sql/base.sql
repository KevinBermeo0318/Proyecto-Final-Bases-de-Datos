DROP DATABASE IF EXISTS salud_vital;
CREATE DATABASE salud_vital
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE salud_vital;

CREATE TABLE especialidades (
  id_especialidad INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL UNIQUE,
  descripcion VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE aseguradoras (
  id_aseguradora INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL UNIQUE,
  nit VARCHAR(20) UNIQUE,
  descuento_porcentaje DECIMAL(5,2) NOT NULL DEFAULT 0,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  CHECK (descuento_porcentaje BETWEEN 0 AND 100)
) ENGINE=InnoDB;

CREATE TABLE tipos_paciente (
  id_tipo_paciente INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(30) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE tipos_consulta (
  id_tipo_consulta INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(50) NOT NULL UNIQUE,
  costo DECIMAL(12,2) NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  CHECK (costo >= 0)
) ENGINE=InnoDB;

CREATE TABLE tipos_servicio (
  id_tipo_servicio INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL UNIQUE,
  descripcion VARCHAR(255),
  costo DECIMAL(12,2) NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  CHECK (costo >= 0)
) ENGINE=InnoDB;

CREATE TABLE usuarios (
  id_usuario INT AUTO_INCREMENT PRIMARY KEY,
  nombre_usuario VARCHAR(50) NOT NULL UNIQUE,
  clave VARCHAR(100) NOT NULL,
  rol VARCHAR(20) NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  CHECK (rol IN ('ADMINISTRADOR','RECEPCIONISTA'))
) ENGINE=InnoDB;

CREATE TABLE personas (
  id_persona INT AUTO_INCREMENT PRIMARY KEY,
  identificacion VARCHAR(20) NOT NULL UNIQUE,
  nombres VARCHAR(100) NOT NULL,
  apellidos VARCHAR(100) NOT NULL,
  fecha_nacimiento DATE,
  sexo VARCHAR(20),
  telefono VARCHAR(30),
  correo VARCHAR(120),
  direccion VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE pacientes (
  id_paciente INT AUTO_INCREMENT PRIMARY KEY,
  id_persona INT NOT NULL UNIQUE,
  id_tipo_paciente INT NOT NULL,
  id_aseguradora INT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  FOREIGN KEY (id_persona) REFERENCES personas(id_persona),
  FOREIGN KEY (id_tipo_paciente) REFERENCES tipos_paciente(id_tipo_paciente),
  FOREIGN KEY (id_aseguradora) REFERENCES aseguradoras(id_aseguradora)
) ENGINE=InnoDB;

CREATE TABLE medicos (
  id_medico INT AUTO_INCREMENT PRIMARY KEY,
  id_persona INT NOT NULL UNIQUE,
  registro_medico VARCHAR(30) NOT NULL UNIQUE,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  FOREIGN KEY (id_persona) REFERENCES personas(id_persona)
) ENGINE=InnoDB;

CREATE TABLE medico_especialidad (
  id_medico INT NOT NULL,
  id_especialidad INT NOT NULL,
  PRIMARY KEY (id_medico, id_especialidad),
  FOREIGN KEY (id_medico) REFERENCES medicos(id_medico),
  FOREIGN KEY (id_especialidad) REFERENCES especialidades(id_especialidad)
) ENGINE=InnoDB;

CREATE TABLE disponibilidad_medicos (
  id_disponibilidad INT AUTO_INCREMENT PRIMARY KEY,
  id_medico INT NOT NULL,
  dia_semana TINYINT NOT NULL,
  hora_inicio TIME NOT NULL,
  hora_fin TIME NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  UNIQUE (id_medico, dia_semana, hora_inicio),
  CHECK (dia_semana BETWEEN 1 AND 7),
  CHECK (hora_fin > hora_inicio),
  FOREIGN KEY (id_medico) REFERENCES medicos(id_medico)
) ENGINE=InnoDB;

CREATE TABLE citas (
  id_cita INT AUTO_INCREMENT PRIMARY KEY,
  id_paciente INT NOT NULL,
  id_medico INT NOT NULL,
  id_tipo_consulta INT NOT NULL,
  fecha DATE NOT NULL,
  hora TIME NOT NULL,
  estado VARCHAR(20) NOT NULL DEFAULT 'AGENDADA',
  observaciones VARCHAR(255),
  fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE (id_medico, fecha, hora),
  CHECK (estado IN ('AGENDADA','EN_CURSO','FINALIZADA','CANCELADA','NO_ASISTIO')),
  FOREIGN KEY (id_paciente) REFERENCES pacientes(id_paciente),
  FOREIGN KEY (id_medico) REFERENCES medicos(id_medico),
  FOREIGN KEY (id_tipo_consulta) REFERENCES tipos_consulta(id_tipo_consulta)
) ENGINE=InnoDB;

CREATE TABLE atenciones (
  id_atencion INT AUTO_INCREMENT PRIMARY KEY,
  id_cita INT NULL,
  id_paciente INT NOT NULL,
  id_medico INT NOT NULL,
  fecha_hora_inicio DATETIME NOT NULL,
  fecha_hora_fin DATETIME NULL,
  observacion VARCHAR(500),
  FOREIGN KEY (id_cita) REFERENCES citas(id_cita),
  FOREIGN KEY (id_paciente) REFERENCES pacientes(id_paciente),
  FOREIGN KEY (id_medico) REFERENCES medicos(id_medico)
) ENGINE=InnoDB;

CREATE TABLE consumos_servicio (
  id_consumo INT AUTO_INCREMENT PRIMARY KEY,
  id_atencion INT NOT NULL,
  id_tipo_servicio INT NOT NULL,
  fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  cantidad INT NOT NULL DEFAULT 1,
  valor_unitario DECIMAL(12,2) NOT NULL,
  CHECK (cantidad > 0),
  CHECK (valor_unitario >= 0),
  FOREIGN KEY (id_atencion) REFERENCES atenciones(id_atencion),
  FOREIGN KEY (id_tipo_servicio) REFERENCES tipos_servicio(id_tipo_servicio)
) ENGINE=InnoDB;

CREATE TABLE facturas (
  id_factura INT AUTO_INCREMENT PRIMARY KEY,
  id_atencion INT NOT NULL UNIQUE,
  fecha_emision DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  subtotal_consulta DECIMAL(12,2) NOT NULL,
  descuento DECIMAL(12,2) NOT NULL DEFAULT 0,
  subtotal_servicios DECIMAL(12,2) NOT NULL DEFAULT 0,
  total DECIMAL(12,2) NOT NULL,
  estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
  CHECK (estado IN ('PENDIENTE','PAGADA','EN_DEUDA')),
  CHECK (subtotal_consulta >= 0 AND descuento >= 0 AND subtotal_servicios >= 0 AND total >= 0),
  FOREIGN KEY (id_atencion) REFERENCES atenciones(id_atencion)
) ENGINE=InnoDB;

CREATE TABLE pagos (
  id_pago INT AUTO_INCREMENT PRIMARY KEY,
  id_factura INT NOT NULL,
  fecha_pago DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  metodo VARCHAR(30) NOT NULL,
  monto DECIMAL(12,2) NOT NULL,
  CHECK (monto > 0),
  FOREIGN KEY (id_factura) REFERENCES facturas(id_factura)
) ENGINE=InnoDB;

CREATE TABLE deudas (
  id_deuda INT AUTO_INCREMENT PRIMARY KEY,
  id_factura INT NOT NULL UNIQUE,
  saldo DECIMAL(12,2) NOT NULL,
  fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
  CHECK (saldo >= 0),
  CHECK (estado IN ('PENDIENTE','PAGADA')),
  FOREIGN KEY (id_factura) REFERENCES facturas(id_factura)
) ENGINE=InnoDB;

INSERT INTO tipos_paciente (nombre) VALUES ('AFILIADO'),('PARTICULAR'),('CONVENIO_EMPRESARIAL');
INSERT INTO especialidades (nombre, descripcion) VALUES
('Medicina General','Consulta general'),('Cardiologia','Especialidad cardiovascular'),
('Odontologia','Atencion odontologica'),('Urgencias','Atencion de urgencias'),
('Fisioterapia','Rehabilitacion fisica'),('Pediatria','Atencion infantil');
INSERT INTO tipos_consulta (nombre,costo) VALUES
('General',80000),('Especializada',120000),('Odontologica',95000),('Urgencias',150000);
INSERT INTO tipos_servicio (nombre,descripcion,costo) VALUES
('Laboratorio','Examenes de laboratorio',45000),('Rayos X','Radiografia',70000),
('Fisioterapia','Sesion de fisioterapia',60000),('Vacunacion','Aplicacion de vacuna',35000);
INSERT INTO aseguradoras (nombre,nit,descuento_porcentaje) VALUES
('Ninguna','-',0),('Seguros Salud Plus','900001',10),('Colsalud Empresarial','900002',15);
INSERT INTO usuarios (nombre_usuario,clave,rol) VALUES
('admin','admin123','ADMINISTRADOR'),('recepcion','recep123','RECEPCIONISTA');

INSERT INTO personas (identificacion,nombres,apellidos,telefono) VALUES
('MD001','Laura','Sandoval','3101000001'),
('MD002','Carlos','Rojas','3101000002'),
('MD003','Maria','Perez','3101000003'),
('MD004','Andres','Diaz','3101000004');
INSERT INTO medicos (id_persona,registro_medico) VALUES
(1,'RM-1001'),(2,'RM-1002'),(3,'RM-1003'),(4,'RM-1004');
INSERT INTO medico_especialidad (id_medico,id_especialidad) VALUES
(1,1),(2,2),(3,3),(4,4);
