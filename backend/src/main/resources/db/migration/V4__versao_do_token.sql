ALTER TABLE `librarian` ADD COLUMN `token_version` int NOT NULL DEFAULT 0;
ALTER TABLE `student` ADD COLUMN `token_version` int NOT NULL DEFAULT 0;
