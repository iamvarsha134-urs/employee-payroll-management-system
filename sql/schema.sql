CREATE DATABASE IF NOT EXISTS payroll_db;
USE payroll_db;

CREATE TABLE employees (
    emp_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    designation VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(15),
    join_date DATE NOT NULL,
    basic_salary DECIMAL(10,2) NOT NULL CHECK (basic_salary > 0)
);

CREATE TABLE payroll (
    payroll_id INT AUTO_INCREMENT PRIMARY KEY,
    emp_id INT NOT NULL,
    pay_month VARCHAR(7) NOT NULL,
    basic DECIMAL(10,2),
    hra DECIMAL(10,2),
    da DECIMAL(10,2),
    conveyance DECIMAL(10,2),
    gross DECIMAL(10,2),
    pf DECIMAL(10,2),
    income_tax DECIMAL(10,2),
    professional_tax DECIMAL(10,2),
    total_deductions DECIMAL(10,2),
    net_salary DECIMAL(10,2),
    generated_on TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (emp_id, pay_month),
    FOREIGN KEY (emp_id) REFERENCES employees(emp_id) ON DELETE CASCADE
);