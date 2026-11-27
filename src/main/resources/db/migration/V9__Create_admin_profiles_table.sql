/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/SQLTemplate.sql to edit this template
 */
/**
 * Author:  Infotech
 * Created: Nov 27, 2026
 */
CREATE TABLE admin_profiles (

    admin_id BIGINT PRIMARY KEY,

    admin_level VARCHAR(50),

    FOREIGN KEY (admin_id)
    REFERENCES users(id)
    ON DELETE CASCADE
);