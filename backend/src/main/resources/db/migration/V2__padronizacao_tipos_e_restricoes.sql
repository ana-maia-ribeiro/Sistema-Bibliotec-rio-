-- =====================================================================
-- V2 - Padronizacao de tipos e restricoes
-- Deixa o banco igual ao que as entidades declaram.
-- Dados conferidos antes: sem quantidades fracionadas ou nulas, sem
-- numeros de estante ou RAs repetidos, sem editora sem descricao.
-- =====================================================================

-- Quantidade de exemplares do lote e numero inteiro (era float)
ALTER TABLE `archive`
  MODIFY `quantity` int NOT NULL DEFAULT 0;

-- Horas sem fracao de segundo (era time(6))
ALTER TABLE `librarian`
  MODIFY `entrance` time NOT NULL,
  MODIFY `exit` time NOT NULL;

ALTER TABLE `stock_entry`
  MODIFY `hour` time NOT NULL;

-- Campos unicos que a entidade ja declarava, mas o banco nao garantia
ALTER TABLE `bookcase`
  ADD CONSTRAINT `uk_bookcase_number` UNIQUE (`number`);

ALTER TABLE `student`
  ADD CONSTRAINT `uk_student_code` UNIQUE (`code`);

-- Editora sempre tem descricao (a entidade ja exige)
ALTER TABLE `publisher`
  MODIFY `description` varchar(255) NOT NULL;
