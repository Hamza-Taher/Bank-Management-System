/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/SQLTemplate.sql to edit this template
 */
/**
 * Author:  Infotech
 * Created: Nov 27, 2026
 */

CREATE TABLE certificate_of_deposit_accounts (

    account_id BIGINT PRIMARY KEY,

    interest_rate DECIMAL(5,2),

    term_in_months INT,

    early_withdrawal_penalty_rate DECIMAL(5,2),

    start_date DATE,

    FOREIGN KEY (account_id)
    REFERENCES accounts(id)
    ON DELETE CASCADE
);