/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/SQLTemplate.sql to edit this template
 */
/**
 * Author:  Infotech
 * Created: Nov 26, 2026
 */
CREATE TABLE accounts (

    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    account_number VARCHAR(30)
    UNIQUE NOT NULL,

    balance DECIMAL(15,2)
    NOT NULL DEFAULT 0,

    user_id BIGINT NOT NULL,
 
    account_type VARCHAR(30) NOT NULL,

    created_at TIMESTAMP
    DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_accounts_user
    FOREIGN KEY (user_id)
    REFERENCES users(id)
);