/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/SQLTemplate.sql to edit this template
 */
/**
 * Author:  Infotech
 * Created: Nov 27, 2026
 */
CREATE TABLE savings_accounts (

    account_id BIGINT PRIMARY KEY,

    interest_rate DECIMAL(5,2),

    withdrawal_limit_per_month INT,

    FOREIGN KEY (account_id)
    REFERENCES accounts(id)
    ON DELETE CASCADE
);