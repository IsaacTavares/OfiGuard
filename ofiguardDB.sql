-- phpMyAdmin SQL Dump
-- version 5.2.0
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 20-11-2025 a las 18:52:18
-- Versión del servidor: 10.4.27-MariaDB
-- Versión de PHP: 8.2.0

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `ofi3`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `administrador`
--

CREATE TABLE `administrador` (
  `id_administrador` int(11) NOT NULL,
  `nombre_administrador` varchar(100) DEFAULT NULL,
  `apellido_paterno_administrador` varchar(100) DEFAULT NULL,
  `apellido_materno_administrador` varchar(100) DEFAULT NULL,
  `usuario_administrador` varchar(50) DEFAULT NULL,
  `contraseña_administrador` varchar(255) DEFAULT NULL,
  `fecha_creacion_administrador` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `administrador`
--

INSERT INTO `administrador` (`id_administrador`, `nombre_administrador`, `apellido_paterno_administrador`, `apellido_materno_administrador`, `usuario_administrador`, `contraseña_administrador`, `fecha_creacion_administrador`) VALUES
(23, 'Isaac', 'Tavares', 'Ponce', 'admin2', '$2a$12$56ztEX0UxCo..RL696w0jOOyivWrPX3LGfm6WCOJkzNMKfJHqZqle', '2025-07-20');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `alerta_falta`
--

CREATE TABLE `alerta_falta` (
  `id_alerta` int(11) NOT NULL,
  `id_guardia` int(11) DEFAULT NULL,
  `fecha_alerta` date DEFAULT NULL,
  `mensaje` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `categoria_falta`
--

CREATE TABLE `categoria_falta` (
  `id_categoria` int(11) NOT NULL,
  `nombre_categoria_falta` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `categoria_falta`
--

INSERT INTO `categoria_falta` (`id_categoria`, `nombre_categoria_falta`) VALUES
(1, 'Reportes Leves'),
(2, 'Reportes Graves'),
(3, 'Reportes Muy Graves');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `estado`
--

CREATE TABLE `estado` (
  `id_estado` int(11) NOT NULL,
  `nombre_estado` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `estado`
--

INSERT INTO `estado` (`id_estado`, `nombre_estado`) VALUES
(1, 'Aguascalientes');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `falta`
--

CREATE TABLE `falta` (
  `id_falta` int(11) NOT NULL,
  `descripcion_falta` varchar(200) DEFAULT NULL,
  `orden_falta` int(11) DEFAULT NULL,
  `categoria_falta_id_categoria` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `falta`
--

INSERT INTO `falta` (`id_falta`, `descripcion_falta`, `orden_falta`, `categoria_falta_id_categoria`) VALUES
(1, 'Impuntualidad / Llegar tarde', 1, 1),
(2, 'No portar el uniforme completo', 2, 1),
(3, 'Mal aspecto físico', 3, 1),
(4, 'No llenar formato requerido', 4, 1),
(5, 'Olvidar portar identificación o documentación operativa', 5, 1),
(6, 'Dormir en el servicio', 1, 2),
(7, 'Faltar al servicio sin previo aviso (1 o 2 veces)', 2, 2),
(8, 'Visitas no autorizadas en el servicio', 3, 2),
(9, 'Negarse a cumplir instrucciones del supervisor', 4, 2),
(10, 'Incidentes con el cliente (mal trato, discusiones)', 5, 2),
(11, 'Robo dentro del servicio', 1, 3),
(12, 'Consumo de drogas o alcohol', 2, 3),
(13, 'Agresión a compañeros o superiores', 3, 3),
(14, 'Acoso (sexual, verbal o físico)', 4, 3),
(15, 'Falsificación de documentos o datos', 5, 3);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `guardia`
--

CREATE TABLE `guardia` (
  `id_guardia` int(11) NOT NULL,
  `imagen_guardia` varchar(255) DEFAULT NULL,
  `nombre_guardia` varchar(100) DEFAULT NULL,
  `apellido_paterno_guardia` varchar(100) DEFAULT NULL,
  `apellido_materno_guardia` varchar(100) DEFAULT NULL,
  `curp_guardia` varchar(18) DEFAULT NULL,
  `rfc_guardia` varchar(13) DEFAULT NULL,
  `nss_guardia` varchar(12) DEFAULT NULL,
  `telefono_guardia` varchar(20) DEFAULT NULL,
  `edad_guardia` int(11) DEFAULT NULL,
  `direccion_guardia` varchar(255) DEFAULT NULL,
  `fecha_ingreso_guardia` date DEFAULT NULL,
  `estatus_guardia` varchar(10) DEFAULT NULL,
  `servicio_id_servicio` int(11) DEFAULT NULL,
  `id_administrador` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `guardia`
--

INSERT INTO `guardia` (`id_guardia`, `imagen_guardia`, `nombre_guardia`, `apellido_paterno_guardia`, `apellido_materno_guardia`, `curp_guardia`, `rfc_guardia`, `nss_guardia`, `telefono_guardia`, `edad_guardia`, `direccion_guardia`, `fecha_ingreso_guardia`, `estatus_guardia`, `servicio_id_servicio`, `id_administrador`) VALUES
(36, 'imagenesGuardia/Gestion guardias Isaac.png', 'Isaac', 'Tavares', 'Ponce', 'TAPI060629HASVNSA0', 'TAPI0909111Q1', '11111111111', '4491201212', 23, 'BERENICE 107 JESUS GOMEZ PORTUGAL', '2025-08-09', 'Activo', 22, 23);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `municipio`
--

CREATE TABLE `municipio` (
  `id_municipio` int(11) NOT NULL,
  `nombre_municipio` varchar(50) DEFAULT NULL,
  `estado_id_estado` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `municipio`
--

INSERT INTO `municipio` (`id_municipio`, `nombre_municipio`, `estado_id_estado`) VALUES
(1, 'Aguascalientes', 1),
(2, 'Rincón de Romos', 1),
(3, 'Calvillo', 1),
(4, 'Jesús María', 1),
(5, 'Asientos', 1),
(6, 'Tepezalá', 1),
(7, 'Cosío', 1),
(8, 'San José de Gracia', 1),
(9, 'Pabellón de Arteaga', 1),
(10, 'El Llano', 1),
(11, 'San Francisco de los Romo', 1);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `reporte`
--

CREATE TABLE `reporte` (
  `id_reporte` int(11) NOT NULL,
  `descripcion_reporte` varchar(200) DEFAULT NULL,
  `observacion_reporte` varchar(200) DEFAULT NULL,
  `fecha_incidente_reporte` date DEFAULT NULL,
  `guardia_id_guardia` int(11) DEFAULT NULL,
  `guardia_servicio_id_servicio` int(11) DEFAULT NULL,
  `id_administrador` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Disparadores `reporte`
--
DELIMITER $$
CREATE TRIGGER `trig_3_reportes_graves` AFTER INSERT ON `reporte` FOR EACH ROW BEGIN
  DECLARE total_graves INT;
  
  SELECT COUNT(*) INTO total_graves
  FROM reporte r
  JOIN reporte_falta rf ON r.id_reporte = rf.reporte_id_reporte
  JOIN falta f ON rf.falta_id_falta = f.id_falta
  WHERE r.guardia_id_guardia = NEW.guardia_id_guardia
    AND f.categoria_falta_id_categoria = 2 -- Graves
    AND r.fecha_incidente_reporte >= DATE_SUB(CURDATE(), INTERVAL 1 MONTH);

  IF total_graves >= 3 THEN
    INSERT INTO alerta_falta (id_guardia, fecha_alerta, mensaje)
    VALUES (NEW.guardia_id_guardia, CURDATE(), 'Guardia con 3 o más reportes graves en el último mes');
  END IF;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `trig_3_reportes_leves` AFTER INSERT ON `reporte` FOR EACH ROW BEGIN
  DECLARE total_leves INT;
  
  SELECT COUNT(*) INTO total_leves
  FROM reporte r
  JOIN reporte_falta rf ON r.id_reporte = rf.reporte_id_reporte
  JOIN falta f ON rf.falta_id_falta = f.id_falta
  WHERE r.guardia_id_guardia = NEW.guardia_id_guardia
    AND f.categoria_falta_id_categoria = 1 -- Leves
    AND r.fecha_incidente_reporte >= DATE_SUB(CURDATE(), INTERVAL 1 MONTH);

  IF total_leves >= 3 THEN
    INSERT INTO alerta_falta (id_guardia, fecha_alerta, mensaje)
    VALUES (NEW.guardia_id_guardia, CURDATE(), 'Guardia con 3 o más reportes leves en el último mes');
  END IF;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `trig_3_reportes_muy_graves` AFTER INSERT ON `reporte` FOR EACH ROW BEGIN
  DECLARE total_muy_graves INT;
  
  SELECT COUNT(*) INTO total_muy_graves
  FROM reporte r
  JOIN reporte_falta rf ON r.id_reporte = rf.reporte_id_reporte
  JOIN falta f ON rf.falta_id_falta = f.id_falta
  WHERE r.guardia_id_guardia = NEW.guardia_id_guardia
    AND f.categoria_falta_id_categoria = 3 -- Muy Graves
    AND r.fecha_incidente_reporte >= DATE_SUB(CURDATE(), INTERVAL 1 MONTH);

  IF total_muy_graves >= 3 THEN
    INSERT INTO alerta_falta (id_guardia, fecha_alerta, mensaje)
    VALUES (NEW.guardia_id_guardia, CURDATE(), 'Guardia con 3 o más reportes muy graves en el último mes');
  END IF;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `verificar_faltas_graves` AFTER INSERT ON `reporte` FOR EACH ROW BEGIN
  DECLARE faltas INT;

  SELECT COUNT(*) INTO faltas
  FROM reporte
  WHERE guardia_id_guardia = NEW.guardia_id_guardia
    AND descripcion_reporte = 'Faltar al servicio'
    AND fecha_incidente_reporte >= DATE_SUB(CURDATE(), INTERVAL 30 DAY);

  IF faltas >= 3 THEN
    INSERT INTO alertas (id_guardia, tipo_alerta, fecha_creacion)
    VALUES (NEW.guardia_id_guardia, '3 faltas graves en 30 días', NOW());
  END IF;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `verificar_faltas_mes` AFTER INSERT ON `reporte` FOR EACH ROW BEGIN
    DECLARE total_faltas INT;

    -- Contar faltas relacionadas con el guardia en el último mes
    SELECT COUNT(*)
    INTO total_faltas
    FROM reporte r
    JOIN reporte_falta rf ON r.id_reporte = rf.reporte_id_reporte
    WHERE r.guardia_id_guardia = NEW.guardia_id_guardia
      AND r.fecha_incidente_reporte >= DATE_SUB(CURDATE(), INTERVAL 1 MONTH);

    IF total_faltas >= 3 THEN
        -- Insertar alerta (aquí deberías tener una tabla de alertas)
        INSERT INTO alerta_falta (id_guardia, fecha_alerta, mensaje)
        VALUES (NEW.guardia_id_guardia, CURDATE(), 'Guardia con 3 o más faltas en el último mes');
    END IF;

END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `reporte_falta`
--

CREATE TABLE `reporte_falta` (
  `reporte_id_reporte` int(11) NOT NULL,
  `falta_id_falta` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Disparadores `reporte_falta`
--
DELIMITER $$
CREATE TRIGGER `tg_rf_ai` AFTER INSERT ON `reporte_falta` FOR EACH ROW BEGIN
  UPDATE reporte r
  SET r.descripcion_reporte = (
    SELECT GROUP_CONCAT(f.descripcion_falta ORDER BY f.orden_falta SEPARATOR ', ')
    FROM reporte_falta rf 
    JOIN falta f ON f.id_falta = rf.falta_id_falta
    WHERE rf.reporte_id_reporte = NEW.reporte_id_reporte
  )
  WHERE r.id_reporte = NEW.reporte_id_reporte;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `verificar_faltas_mes_rf` AFTER INSERT ON `reporte_falta` FOR EACH ROW BEGIN
    DECLARE total_faltas INT;

    SELECT COUNT(*)
    INTO total_faltas
    FROM reporte r
    JOIN reporte_falta rf ON r.id_reporte = rf.reporte_id_reporte
    WHERE r.guardia_id_guardia = (
        SELECT guardia_id_guardia
        FROM reporte
        WHERE id_reporte = NEW.reporte_id_reporte
    )
    AND r.fecha_incidente_reporte >= DATE_SUB(CURDATE(), INTERVAL 1 MONTH);

    IF total_faltas >= 3 THEN
        INSERT INTO alerta_falta (id_guardia, fecha_alerta, mensaje)
        VALUES (
            (SELECT guardia_id_guardia FROM reporte WHERE id_reporte = NEW.reporte_id_reporte),
            CURDATE(),
            'Guardia con 3 o más faltas en el último mes'
        );
    END IF;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `verificar_graves_mes` AFTER INSERT ON `reporte_falta` FOR EACH ROW BEGIN
    DECLARE id_guardia_aux INT;
    DECLARE total_faltas INT;

    SELECT guardia_id_guardia INTO id_guardia_aux
    FROM reporte
    WHERE id_reporte = NEW.reporte_id_reporte;

    SELECT COUNT(*)
    INTO total_faltas
    FROM reporte r
    JOIN reporte_falta rf ON r.id_reporte = rf.reporte_id_reporte
    JOIN falta f ON f.id_falta = rf.falta_id_falta
    WHERE r.guardia_id_guardia = id_guardia_aux
      AND r.fecha_incidente_reporte >= DATE_SUB(CURDATE(), INTERVAL 1 MONTH)
      AND f.categoria_falta_id_categoria = 2;

    IF total_faltas >= 3 THEN
        INSERT INTO alerta_falta (id_guardia, fecha_alerta, mensaje)
        VALUES (id_guardia_aux, CURDATE(), 'Guardia con 3 o más reportes graves en el último mes');
    END IF;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `verificar_leves_mes` AFTER INSERT ON `reporte_falta` FOR EACH ROW BEGIN
    DECLARE id_guardia_aux INT;
    DECLARE total_faltas INT;

    -- Guardar guardia del reporte
    SELECT guardia_id_guardia INTO id_guardia_aux
    FROM reporte
    WHERE id_reporte = NEW.reporte_id_reporte;

    -- Contar faltas leves (categoria_falta_id_categoria = 1) en último mes
    SELECT COUNT(*)
    INTO total_faltas
    FROM reporte r
    JOIN reporte_falta rf ON r.id_reporte = rf.reporte_id_reporte
    JOIN falta f ON f.id_falta = rf.falta_id_falta
    WHERE r.guardia_id_guardia = id_guardia_aux
      AND r.fecha_incidente_reporte >= DATE_SUB(CURDATE(), INTERVAL 1 MONTH)
      AND f.categoria_falta_id_categoria = 1;

    -- Insertar alerta si es >= 3
    IF total_faltas >= 3 THEN
        INSERT INTO alerta_falta (id_guardia, fecha_alerta, mensaje)
        VALUES (id_guardia_aux, CURDATE(), 'Guardia con 3 o más reportes leves en el último mes');
    END IF;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `verificar_muy_graves_mes` AFTER INSERT ON `reporte_falta` FOR EACH ROW BEGIN
    DECLARE id_guardia_aux INT;
    DECLARE total_faltas INT;

    SELECT guardia_id_guardia INTO id_guardia_aux
    FROM reporte
    WHERE id_reporte = NEW.reporte_id_reporte;

    SELECT COUNT(*)
    INTO total_faltas
    FROM reporte r
    JOIN reporte_falta rf ON r.id_reporte = rf.reporte_id_reporte
    JOIN falta f ON f.id_falta = rf.falta_id_falta
    WHERE r.guardia_id_guardia = id_guardia_aux
      AND r.fecha_incidente_reporte >= DATE_SUB(CURDATE(), INTERVAL 1 MONTH)
      AND f.categoria_falta_id_categoria = 3;

    IF total_faltas >= 3 THEN
        INSERT INTO alerta_falta (id_guardia, fecha_alerta, mensaje)
        VALUES (id_guardia_aux, CURDATE(), 'Guardia con 3 o más reportes muy graves en el último mes');
    END IF;
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `servicio`
--

CREATE TABLE `servicio` (
  `id_servicio` int(11) NOT NULL,
  `nombre_servicio` varchar(100) DEFAULT NULL,
  `telefono_servicio` varchar(15) DEFAULT NULL,
  `nombre_responsable_servicio` varchar(100) DEFAULT NULL,
  `direccion_servicio` varchar(100) DEFAULT NULL,
  `fraccionamiento_servicio` varchar(100) DEFAULT NULL,
  `codigo_postal_servicio` varchar(10) DEFAULT NULL,
  `municipio_id_municipio` int(11) DEFAULT NULL,
  `estatus_servicio` varchar(10) DEFAULT NULL,
  `id_administrador` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `servicio`
--

INSERT INTO `servicio` (`id_servicio`, `nombre_servicio`, `telefono_servicio`, `nombre_responsable_servicio`, `direccion_servicio`, `fraccionamiento_servicio`, `codigo_postal_servicio`, `municipio_id_municipio`, `estatus_servicio`, `id_administrador`) VALUES
(22, 'San Marcos Norte', '1236771212', 'Ing. Isaac Tavares Ponce', 'BLVD. salida a Zacatecas', 'Trojes de Alonso', '20123', 1, 'Activo', 23);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `telefonos`
--

CREATE TABLE `telefonos` (
  `telefono` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `administrador`
--
ALTER TABLE `administrador`
  ADD PRIMARY KEY (`id_administrador`),
  ADD UNIQUE KEY `usuario` (`usuario_administrador`);

--
-- Indices de la tabla `alerta_falta`
--
ALTER TABLE `alerta_falta`
  ADD PRIMARY KEY (`id_alerta`);

--
-- Indices de la tabla `categoria_falta`
--
ALTER TABLE `categoria_falta`
  ADD PRIMARY KEY (`id_categoria`);

--
-- Indices de la tabla `estado`
--
ALTER TABLE `estado`
  ADD PRIMARY KEY (`id_estado`);

--
-- Indices de la tabla `falta`
--
ALTER TABLE `falta`
  ADD PRIMARY KEY (`id_falta`),
  ADD KEY `categoria_falta_id_categoria` (`categoria_falta_id_categoria`);

--
-- Indices de la tabla `guardia`
--
ALTER TABLE `guardia`
  ADD PRIMARY KEY (`id_guardia`),
  ADD KEY `servicio_id_servicio` (`servicio_id_servicio`),
  ADD KEY `id_administrador` (`id_administrador`);

--
-- Indices de la tabla `municipio`
--
ALTER TABLE `municipio`
  ADD PRIMARY KEY (`id_municipio`),
  ADD KEY `estado_id_estado` (`estado_id_estado`);

--
-- Indices de la tabla `reporte`
--
ALTER TABLE `reporte`
  ADD PRIMARY KEY (`id_reporte`),
  ADD KEY `guardia_id_guardia` (`guardia_id_guardia`),
  ADD KEY `guardia_servicio_id_servicio` (`guardia_servicio_id_servicio`),
  ADD KEY `id_administrador` (`id_administrador`);

--
-- Indices de la tabla `reporte_falta`
--
ALTER TABLE `reporte_falta`
  ADD PRIMARY KEY (`reporte_id_reporte`,`falta_id_falta`),
  ADD KEY `falta_id_falta` (`falta_id_falta`);

--
-- Indices de la tabla `servicio`
--
ALTER TABLE `servicio`
  ADD PRIMARY KEY (`id_servicio`),
  ADD KEY `municipio_id_municipio` (`municipio_id_municipio`),
  ADD KEY `id_administrador` (`id_administrador`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `administrador`
--
ALTER TABLE `administrador`
  MODIFY `id_administrador` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=40;

--
-- AUTO_INCREMENT de la tabla `alerta_falta`
--
ALTER TABLE `alerta_falta`
  MODIFY `id_alerta` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=22;

--
-- AUTO_INCREMENT de la tabla `categoria_falta`
--
ALTER TABLE `categoria_falta`
  MODIFY `id_categoria` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT de la tabla `estado`
--
ALTER TABLE `estado`
  MODIFY `id_estado` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT de la tabla `falta`
--
ALTER TABLE `falta`
  MODIFY `id_falta` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=19;

--
-- AUTO_INCREMENT de la tabla `guardia`
--
ALTER TABLE `guardia`
  MODIFY `id_guardia` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=41;

--
-- AUTO_INCREMENT de la tabla `municipio`
--
ALTER TABLE `municipio`
  MODIFY `id_municipio` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT de la tabla `reporte`
--
ALTER TABLE `reporte`
  MODIFY `id_reporte` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=55;

--
-- AUTO_INCREMENT de la tabla `servicio`
--
ALTER TABLE `servicio`
  MODIFY `id_servicio` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=23;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `falta`
--
ALTER TABLE `falta`
  ADD CONSTRAINT `falta_ibfk_1` FOREIGN KEY (`categoria_falta_id_categoria`) REFERENCES `categoria_falta` (`id_categoria`);

--
-- Filtros para la tabla `guardia`
--
ALTER TABLE `guardia`
  ADD CONSTRAINT `guardia_ibfk_1` FOREIGN KEY (`servicio_id_servicio`) REFERENCES `servicio` (`id_servicio`),
  ADD CONSTRAINT `guardia_ibfk_2` FOREIGN KEY (`id_administrador`) REFERENCES `administrador` (`id_administrador`);

--
-- Filtros para la tabla `municipio`
--
ALTER TABLE `municipio`
  ADD CONSTRAINT `municipio_ibfk_1` FOREIGN KEY (`estado_id_estado`) REFERENCES `estado` (`id_estado`);

--
-- Filtros para la tabla `reporte`
--
ALTER TABLE `reporte`
  ADD CONSTRAINT `reporte_ibfk_1` FOREIGN KEY (`guardia_id_guardia`) REFERENCES `guardia` (`id_guardia`),
  ADD CONSTRAINT `reporte_ibfk_2` FOREIGN KEY (`guardia_servicio_id_servicio`) REFERENCES `servicio` (`id_servicio`),
  ADD CONSTRAINT `reporte_ibfk_3` FOREIGN KEY (`id_administrador`) REFERENCES `administrador` (`id_administrador`);

--
-- Filtros para la tabla `reporte_falta`
--
ALTER TABLE `reporte_falta`
  ADD CONSTRAINT `reporte_falta_ibfk_1` FOREIGN KEY (`reporte_id_reporte`) REFERENCES `reporte` (`id_reporte`),
  ADD CONSTRAINT `reporte_falta_ibfk_2` FOREIGN KEY (`falta_id_falta`) REFERENCES `falta` (`id_falta`);

--
-- Filtros para la tabla `servicio`
--
ALTER TABLE `servicio`
  ADD CONSTRAINT `servicio_ibfk_1` FOREIGN KEY (`municipio_id_municipio`) REFERENCES `municipio` (`id_municipio`),
  ADD CONSTRAINT `servicio_ibfk_2` FOREIGN KEY (`id_administrador`) REFERENCES `administrador` (`id_administrador`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
