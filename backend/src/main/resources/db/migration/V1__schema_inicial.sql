-- =====================================================================
-- V1 - Schema inicial
-- Retrato do banco como estava antes de adotar o Flyway (criado pelo
-- Hibernate com ddl-auto=update). No banco que ja existia, este script
-- NAO roda: o Flyway apenas marca o banco como V1 (baseline).
-- Num banco vazio, ele cria todas as tabelas.
-- Ordem: primeiro as tabelas sem chave estrangeira.
-- =====================================================================

CREATE TABLE `type` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` int NOT NULL,
  `description` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6phb53alqcmb7j69am501p02w` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `publisher` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` int NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `bookcase` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `hallway` varchar(255) NOT NULL,
  `number` int NOT NULL,
  `shelf` varchar(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `course` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `classroom` varchar(255) NOT NULL,
  `description` varchar(255) NOT NULL,
  `nivel` int NOT NULL,
  `runner` varchar(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `librarian` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `email` varchar(255) NOT NULL,
  `entrance` time(6) NOT NULL,
  `exit` time(6) NOT NULL,
  `name` varchar(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `archive` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `edition` int NOT NULL,
  `location` varchar(255) DEFAULT NULL,
  `quantity` float DEFAULT NULL,
  `title` varchar(255) NOT NULL,
  `volume` int DEFAULT NULL,
  `year` int NOT NULL,
  `bookcase_id` bigint NOT NULL,
  `publisher_id` bigint NOT NULL,
  `typebook_id` bigint NOT NULL,
  `author` varchar(255) NOT NULL,
  `subtitle` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK2uuy26bertfkqoh2c2jo8375o` (`bookcase_id`),
  KEY `FKlj13cxp7unlbeig9d05p1qdff` (`publisher_id`),
  KEY `FKjvtaiupmvgfu3hppwce4v9glq` (`typebook_id`),
  CONSTRAINT `FK2uuy26bertfkqoh2c2jo8375o` FOREIGN KEY (`bookcase_id`) REFERENCES `bookcase` (`id`),
  CONSTRAINT `FKjvtaiupmvgfu3hppwce4v9glq` FOREIGN KEY (`typebook_id`) REFERENCES `type` (`id`),
  CONSTRAINT `FKlj13cxp7unlbeig9d05p1qdff` FOREIGN KEY (`publisher_id`) REFERENCES `publisher` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `book` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` int NOT NULL,
  `id_archive` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_book_code` (`code`),
  KEY `FKgthhwsd3ir7b0grhn8njn5a34` (`id_archive`),
  CONSTRAINT `FKgthhwsd3ir7b0grhn8njn5a34` FOREIGN KEY (`id_archive`) REFERENCES `archive` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `stock_entry` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `date` date NOT NULL,
  `hour` time(6) NOT NULL,
  `quantity` int NOT NULL,
  `archive_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKas68ravfbuwyi93ci407lo35v` (`archive_id`),
  CONSTRAINT `FKas68ravfbuwyi93ci407lo35v` FOREIGN KEY (`archive_id`) REFERENCES `archive` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `student` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` varchar(5) NOT NULL,
  `email` varchar(255) DEFAULT NULL,
  `name` varchar(255) NOT NULL,
  `semester` int NOT NULL,
  `id_course` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK8vv1wsmmptm1gsc230wg2r1ie` (`id_course`),
  CONSTRAINT `FK8vv1wsmmptm1gsc230wg2r1ie` FOREIGN KEY (`id_course`) REFERENCES `course` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `borrow` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `book_id` bigint NOT NULL,
  `librarian_id` bigint NOT NULL,
  `dateborrow` date NOT NULL,
  `datereturn` date DEFAULT NULL,
  `student_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKgqh01ty3c1u7ja2rjdua05c36` (`book_id`),
  KEY `FK3twbp98p2dqf70gydf6krnjt6` (`librarian_id`),
  KEY `FKewy8uu31r6148ei76v1gk65rj` (`student_id`),
  CONSTRAINT `FK3twbp98p2dqf70gydf6krnjt6` FOREIGN KEY (`librarian_id`) REFERENCES `librarian` (`id`),
  CONSTRAINT `FKewy8uu31r6148ei76v1gk65rj` FOREIGN KEY (`student_id`) REFERENCES `student` (`id`),
  CONSTRAINT `FKgqh01ty3c1u7ja2rjdua05c36` FOREIGN KEY (`book_id`) REFERENCES `book` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
