/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/SQLTemplate.sql to edit this template
 */
/**
 * Author:  Infotech
 * Created: Nov 26, 2026
 */
CREATE TABLE wallets (

    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    owner_id BIGINT NOT NULL,

    balance DECIMAL(15,2) DEFAULT 0,

    status VARCHAR(20) DEFAULT 'ACTIVE',

    FOREIGN KEY(owner_id)
    REFERENCES users(id)
);