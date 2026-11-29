-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Tempo de geração: 29/11/2026 às 14:07
-- Versão do servidor: 10.11.19-MariaDB
-- Versão do PHP: 8.3.37

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Banco de dados: `projeto a3`
--

-- --------------------------------------------------------

--
-- Estrutura para tabela `cadastro_candidato`
--

CREATE TABLE `cadastro_candidato` (
  `ID_candidato` int(10) NOT NULL,
  `Nome` text NOT NULL,
  `Foto_identificacao` varchar(255) NOT NULL,
  `Numero` int(4) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `cadastro_candidato`
--

INSERT INTO `cadastro_candidato` (`ID_candidato`, `Nome`, `Foto_identificacao`, `Numero`) VALUES
(1, 'teste', 'uploads/candidato_123.png', 123);

--
-- Índices para tabelas despejadas
--

--
-- Índices de tabela `cadastro_candidato`
--
ALTER TABLE `cadastro_candidato`
  ADD PRIMARY KEY (`ID_candidato`),
  ADD UNIQUE KEY `uk_numero` (`Numero`);

--
-- AUTO_INCREMENT para tabelas despejadas
--

--
-- AUTO_INCREMENT de tabela `cadastro_candidato`
--
ALTER TABLE `cadastro_candidato`
  MODIFY `ID_candidato` int(10) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
