/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/SQLTemplate.sql to edit this template
 */
/**
 * Author:  Infotech
 * Created: Nov 26, 2026
 */
CREATE TABLE loans (

    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    borrower_id BIGINT NOT NULL,

    amount DECIMAL(15,2),

    repayment_months INT,

    loan_status VARCHAR(30),

    created_date DATE,

    FOREIGN KEY(borrower_id)
    REFERENCES users(id)
);