CREATE DATABASE IF NOT EXISTS arte;
USE arte;

CREATE TABLE Tecnicas (
    id_tecnica INT PRIMARY KEY AUTO_INCREMENT,
    nombre_tecnica VARCHAR(100) NOT NULL UNIQUE,
    descripcion_tecnica TEXT
);

CREATE TABLE Colecciones (
    id_coleccion INT PRIMARY KEY AUTO_INCREMENT,
    nombre_coleccion VARCHAR(100) NOT NULL UNIQUE,
    descripcion_coleccion TEXT,
    activa BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE Materiales (
    id_material INT PRIMARY KEY AUTO_INCREMENT,
    nombre_material VARCHAR(100) NOT NULL UNIQUE,
    descripcion_material TEXT
);

CREATE TABLE Usuarios (
    id_usuario INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    rol VARCHAR(30) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE Clientes (
    id_cliente INT PRIMARY KEY AUTO_INCREMENT,
    nombre_cliente VARCHAR(120) NOT NULL,
    tipo_cliente VARCHAR(30) NOT NULL,
    telefono_cliente VARCHAR(20),
    correo_cliente VARCHAR(100) UNIQUE
);

CREATE TABLE Piezas (
    id_pieza INT PRIMARY KEY AUTO_INCREMENT,
    id_coleccion INT,
    id_tecnica INT NOT NULL,
    nombre_pieza VARCHAR(150) NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    concepto TEXT,
    medidas VARCHAR(50),
    precio DECIMAL(10, 2) NOT NULL,
    estado VARCHAR(30) NOT NULL,
    ubicacion_actual VARCHAR(100) NOT NULL,
    visible_publico BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_creacion DATE,
    FOREIGN KEY (id_coleccion) REFERENCES Colecciones(id_coleccion),
    FOREIGN KEY (id_tecnica) REFERENCES Tecnicas(id_tecnica)
);

CREATE TABLE Piezas_Material (
    id_pieza INT NOT NULL,
    id_material INT NOT NULL,
    cantidad_aprox VARCHAR(50),
    PRIMARY KEY (id_pieza, id_material),
    FOREIGN KEY (id_pieza) REFERENCES Piezas(id_pieza),
    FOREIGN KEY (id_material) REFERENCES Materiales(id_material)
);

CREATE TABLE Fotografias (
    id_fotografia INT PRIMARY KEY AUTO_INCREMENT,
    id_pieza INT NOT NULL,
    url_imagen VARCHAR(255) NOT NULL,
    es_principal BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (id_pieza) REFERENCES Piezas(id_pieza)
);

CREATE TABLE Historial_Movimientos (
    id_historial INT PRIMARY KEY AUTO_INCREMENT,
    id_pieza INT NOT NULL,
    id_usuario INT NOT NULL,
    estado_anterior VARCHAR(30),
    estado_nuevo VARCHAR(30) NOT NULL,
    ubicacion_anterior VARCHAR(100),
    ubicacion_nueva VARCHAR(100) NOT NULL,
    fecha_movimiento DATETIME NOT NULL,
    FOREIGN KEY (id_pieza) REFERENCES Piezas(id_pieza),
    FOREIGN KEY (id_usuario) REFERENCES Usuarios(id_usuario)
);

CREATE TABLE Ventas (
    id_venta INT PRIMARY KEY AUTO_INCREMENT,
    id_pieza INT NOT NULL UNIQUE,
    id_cliente INT NOT NULL,
    fecha_venta DATETIME NOT NULL,
    precio_venta DECIMAL(10, 2) NOT NULL,
    metodo_pago VARCHAR(40) NOT NULL,
    FOREIGN KEY (id_pieza) REFERENCES Piezas(id_pieza),
    FOREIGN KEY (id_cliente) REFERENCES Clientes(id_cliente)
);

CREATE TABLE Prestamos (
    id_prestamo INT PRIMARY KEY AUTO_INCREMENT,
    id_pieza INT NOT NULL,
    id_cliente INT NOT NULL,
    fecha_prestamo DATE NOT NULL,
    fecha_devolucion_estimada DATE NOT NULL,
    fecha_devolucion_real DATE,
    estado_prestamo VARCHAR(30) NOT NULL,
    FOREIGN KEY (id_pieza) REFERENCES Piezas(id_pieza),
    FOREIGN KEY (id_cliente) REFERENCES Clientes(id_cliente)
);

CREATE TABLE Solicitudes_Interes (
    id_solicitud INT PRIMARY KEY AUTO_INCREMENT,
    id_pieza INT NOT NULL,
    nombre_interesado VARCHAR(120) NOT NULL,
    correo_interesado VARCHAR(100),
    telefono_interesado VARCHAR(20),
    mensaje TEXT,
    fecha_solicitud DATETIME NOT NULL,
    atendido BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (id_pieza) REFERENCES Piezas(id_pieza)
);