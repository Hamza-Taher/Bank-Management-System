/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/SQLTemplate.sql to edit this template
 */
/**
 * Author:  Infotech
 * Created: Nov 27, 2026
 */
CREATE TABLE bank_employee_profiles (

    employee_id BIGINT PRIMARY KEY,

    department VARCHAR(100),

    salary DECIMAL(15,2),

    FOREIGN KEY (employee_id)
    REFERENCES users(id)
    ON DELETE CASCADE
);