CREATE DATABASE IF NOT EXISTS ocms;
USE ocms;

CREATE TABLE IF NOT EXISTS courses (
  code VARCHAR(6) PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  duration VARCHAR(50) NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  students INT NOT NULL DEFAULT 0
);


INSERT INTO courses(code, name, duration, price, students) VALUES
('NEX001','Python Programming','3 months',15000,2),
('NEX002','Web Development','4 months',20000,1);

select * from course;
