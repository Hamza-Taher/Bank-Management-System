/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/SQLTemplate.sql to edit this template
 */
/**
 * Author:  Infotech
 * Created: Nov 27, 2026
 */
CREATE TABLE financial_manager_profiles (

    manager_id BIGINT PRIMARY KEY,

    max_loan_approval_limit DECIMAL(15,2),

    FOREIGN KEY (manager_id)
    REFERENCES users(id)
    ON DELETE CASCADE
);