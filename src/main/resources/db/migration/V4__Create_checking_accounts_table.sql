/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/SQLTemplate.sql to edit this template
 */
/**
 * Author:  Infotech
 * Created: Nov 27, 2026
 */

CREATE TABLE checking_accounts (

    account_id BIGINT PRIMARY KEY,

    overdraft_limit DECIMAL(15,2),

    FOREIGN KEY (account_id)
    REFERENCES accounts(id)
    ON DELETE CASCADE
);