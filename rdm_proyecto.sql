-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Nov 17, 2025 at 08:58 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `rdm_proyecto`
--

DELIMITER $$
--
-- Procedures
--
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_obtener_estadisticas` ()   BEGIN
    SELECT * FROM vista_estadisticas;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_obtener_mascotas_usuario` (IN `p_id_usuario` INT)   BEGIN
    SELECT * FROM mascotas WHERE id_usuario = p_id_usuario ORDER BY fecha_registro DESC;
END$$

DELIMITER ;

-- --------------------------------------------------------

--
-- Table structure for table `mascotas`
--

CREATE TABLE `mascotas` (
  `id` int(11) NOT NULL,
  `id_usuario` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `especie` varchar(50) DEFAULT NULL,
  `raza` varchar(50) DEFAULT NULL,
  `edad` int(11) DEFAULT NULL,
  `color` varchar(30) DEFAULT NULL,
  `peso` decimal(5,2) DEFAULT NULL,
  `fecha_registro` timestamp NOT NULL DEFAULT current_timestamp(),
  `notas` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `mascotas`
--

INSERT INTO `mascotas` (`id`, `id_usuario`, `nombre`, `especie`, `raza`, `edad`, `color`, `peso`, `fecha_registro`, `notas`) VALUES
(1, 4, 'Firulais', 'Perro', 'Labrador', 3, 'Dorado', 25.50, '2025-11-04 00:44:47', 'Muy juguetón y amigable'),
(2, 4, 'Michi', 'Gato', 'Siamés', 2, 'Blanco', 4.20, '2025-11-04 00:44:47', 'Le gusta dormir en el sofá'),
(3, 5, 'Rex', 'Perro', 'Pastor Alemán', 4, 'Negro', 30.00, '2025-11-04 00:44:47', 'Excelente perro guardián'),
(4, 5, 'Luna', 'Gato', 'Persa', 1, 'Gris', 3.80, '2025-11-04 00:44:47', 'Tímida pero cariñosa'),
(5, 6, 'Bobby', 'Perro', 'Chihuahua', 5, 'Café', 2.50, '2025-11-04 00:44:47', 'Pequeño pero valiente'),
(6, 7, 'Simba', 'Gato', 'Mestizo', 2, 'Naranja', 4.50, '2025-11-04 00:44:47', 'Le encanta trepar'),
(7, 8, 'Max', 'Perro', 'Bulldog', 3, 'Blanco', 18.00, '2025-11-04 00:44:47', 'Tranquilo y dormilón'),
(8, 9, 'Nala', 'Gato', 'Angora', 2, 'Negro', 3.90, '2025-11-04 00:44:47', 'Muy curiosa'),
(9, 10, 'Rocky', 'Perro', 'Boxer', 4, 'Atigrado', 28.00, '2025-11-04 00:44:47', 'Energético y juguetón'),
(10, 11, 'Pelusa', 'Perro', 'French', 6, 'Blanco', 6.00, '2025-11-04 02:10:35', NULL),
(11, 11, 'Pelusa', 'Perro', 'sii', 8, 'sss', 7.00, '2025-11-04 02:11:20', NULL),
(12, 12, 'Waos', 'Gato', 'Americano', 3, 'negro', 6.00, '2025-11-04 02:24:04', NULL),
(13, 13, 'Raul', 'Gato', 'Americano', 6, 'Naranja Con Blanco', 6.00, '2025-11-04 03:21:10', NULL),
(14, 14, 'Nena', 'Perro', 'Cruza', 7, 'Cafe', 9.00, '2025-11-04 16:22:36', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `usuarios`
--

CREATE TABLE `usuarios` (
  `id` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `tipo` enum('usuario','admin') NOT NULL,
  `fecha_registro` timestamp NOT NULL DEFAULT current_timestamp(),
  `activo` tinyint(4) DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `usuarios`
--

INSERT INTO `usuarios` (`id`, `nombre`, `email`, `password`, `tipo`, `fecha_registro`, `activo`) VALUES
(1, 'Administrador Principal', 'admin@tlaxiaco.com', '123456', 'admin', '2025-11-04 00:44:46', 1),
(2, 'Carlos Mendoza', 'carlos@tlaxiaco.com', '123456', 'admin', '2025-11-04 00:44:46', 1),
(3, 'Laura Silva', 'laura@tlaxiaco.com', '123456', 'admin', '2025-11-04 00:44:46', 1),
(4, 'Juan Pérez', 'juan@gmail.com', '123456', 'usuario', '2025-11-04 00:44:47', 1),
(5, 'María García', 'maria@gmail.com', '123456', 'usuario', '2025-11-04 00:44:47', 1),
(6, 'Pedro López', 'pedro@gmail.com', '123456', 'usuario', '2025-11-04 00:44:47', 1),
(7, 'Ana Martínez', 'ana@gmail.com', '123456', 'usuario', '2025-11-04 00:44:47', 1),
(8, 'Luis Rodríguez', 'luis@gmail.com', '123456', 'usuario', '2025-11-04 00:44:47', 1),
(9, 'Sofia Hernández', 'sofia@gmail.com', '123456', 'usuario', '2025-11-04 00:44:47', 1),
(10, 'Miguel Torres', 'miguel@gmail.com', '123456', 'usuario', '2025-11-04 00:44:47', 1),
(11, 'aaa', 'aaa@gmail.com', '123456', 'usuario', '2025-11-04 02:09:28', 1),
(12, 'Miguel', 'migue@gmail.com', '123456', 'usuario', '2025-11-04 02:23:10', 1),
(13, 'Marcos', 'marcos@gmail.com', '123456', 'usuario', '2025-11-04 03:20:09', 1),
(14, 'Gibran Jesus Vasquez Reyes', 'gibran@gmail.com', '123456', 'usuario', '2025-11-04 16:21:45', 1);

-- --------------------------------------------------------

--
-- Stand-in structure for view `vista_estadisticas`
-- (See below for the actual view)
--
CREATE TABLE `vista_estadisticas` (
`total_usuarios` bigint(21)
,`total_usuarios_normales` bigint(21)
,`total_administradores` bigint(21)
,`total_mascotas` bigint(21)
,`total_especies` bigint(21)
);

-- --------------------------------------------------------

--
-- Stand-in structure for view `vista_usuarios_mascotas`
-- (See below for the actual view)
--
CREATE TABLE `vista_usuarios_mascotas` (
`id` int(11)
,`nombre` varchar(100)
,`email` varchar(100)
,`tipo` enum('usuario','admin')
,`fecha_registro` timestamp
,`total_mascotas` bigint(21)
);

-- --------------------------------------------------------

--
-- Structure for view `vista_estadisticas`
--
DROP TABLE IF EXISTS `vista_estadisticas`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `vista_estadisticas`  AS SELECT (select count(0) from `usuarios`) AS `total_usuarios`, (select count(0) from `usuarios` where `usuarios`.`tipo` = 'usuario') AS `total_usuarios_normales`, (select count(0) from `usuarios` where `usuarios`.`tipo` = 'admin') AS `total_administradores`, (select count(0) from `mascotas`) AS `total_mascotas`, (select count(distinct `mascotas`.`especie`) from `mascotas`) AS `total_especies` ;

-- --------------------------------------------------------

--
-- Structure for view `vista_usuarios_mascotas`
--
DROP TABLE IF EXISTS `vista_usuarios_mascotas`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `vista_usuarios_mascotas`  AS SELECT `u`.`id` AS `id`, `u`.`nombre` AS `nombre`, `u`.`email` AS `email`, `u`.`tipo` AS `tipo`, `u`.`fecha_registro` AS `fecha_registro`, count(`m`.`id`) AS `total_mascotas` FROM (`usuarios` `u` left join `mascotas` `m` on(`u`.`id` = `m`.`id_usuario`)) GROUP BY `u`.`id` ;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `mascotas`
--
ALTER TABLE `mascotas`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_usuario` (`id_usuario`),
  ADD KEY `idx_especie` (`especie`);

--
-- Indexes for table `usuarios`
--
ALTER TABLE `usuarios`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `mascotas`
--
ALTER TABLE `mascotas`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- AUTO_INCREMENT for table `usuarios`
--
ALTER TABLE `usuarios`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `mascotas`
--
ALTER TABLE `mascotas`
  ADD CONSTRAINT `mascotas_ibfk_1` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
