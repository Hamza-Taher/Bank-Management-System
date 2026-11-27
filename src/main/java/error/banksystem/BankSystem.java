/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package error.banksystem;

import error.banksystem.database.DBConnection;
import java.sql.Connection;

public class BankSystem {

    public static void main(String[] args) {

        try (Connection connection =
                     DBConnection.getConnection()) {

            System.out.println("Connected Successfully");

            System.out.println(
                    connection.getMetaData()
                            .getDatabaseProductName()
            );

        } catch (Exception e) {

            e.printStackTrace();

        }

    }

}

