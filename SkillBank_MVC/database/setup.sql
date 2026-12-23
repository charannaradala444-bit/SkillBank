-- Optional: if the MySQL account cannot create a database, run this as MySQL administrator.
CREATE DATABASE IF NOT EXISTS skillbank_mvc CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE skillbank_mvc;
-- Hibernate creates the tables and relationships at startup.
SHOW TABLES;
