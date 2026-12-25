-- =====================================================================
-- V3 - Autenticacao (login de bibliotecarios e alunos)
-- As senhas ficam criptografadas com BCrypt (60 caracteres).
-- Registros que ja existiam ficam sem senha: so conseguem entrar depois
-- que um ADMIN/bibliotecario definir uma senha pelo PUT.
-- =====================================================================

-- Bibliotecario: login pelo e-mail (agora unico), senha e perfil
ALTER TABLE `librarian`
  ADD COLUMN `password` varchar(100) NULL,
  ADD COLUMN `role` varchar(20) NOT NULL DEFAULT 'LIBRARIAN',
  ADD CONSTRAINT `uk_librarian_email` UNIQUE (`email`);

-- Aluno: login pelo RA (code, que ja e unico) e senha
ALTER TABLE `student`
  ADD COLUMN `password` varchar(100) NULL;
