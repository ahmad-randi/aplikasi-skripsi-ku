/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package koneksi;

import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author Randi
 */
public class Koneksi {
    private static java.sql.Connection Koneksi;
    
    public static java.sql.Connection getKoneksi(){
        if(Koneksi == null){
            try{
                String url = "jdbc:mysql://localhost/db_diagnosis_smartphone";
                String user = "root";
                String Password = "";
                
                DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());
                Koneksi = DriverManager.getConnection(url, user, Password);
            }catch(SQLException e){
                System.out.println("Eroor membuat koneksi" +e);
            }
        }
        return Koneksi;
    }
}
