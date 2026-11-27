/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/SQLTemplate.sql to edit this template
 */
/**
 * Author:  Infotech
 * Created: Nov 26, 2026
 */
CREATE TABLE transactions (

    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    from_account_number VARCHAR(30),

    to_account_number VARCHAR(30),

    amount DECIMAL(15,2) NOT NULL,
    

    transaction_type VARCHAR(30) NOT NULL,

    created_at TIMESTAMP
    DEFAULT CURRENT_TIMESTAMP
);