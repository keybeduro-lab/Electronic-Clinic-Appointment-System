package Clinic;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class initializeDatabase{
    public static void main(String[] args){
        String url = "jdbc:mysql://localhost:3306/clinic"; 
        String username = "root"; 
        String password = ""; 
        
        try(Connection conn = DriverManager.getConnection(url, username, password)){
            insertAcct(conn, "admin_accounts", "admin", "admin123");

            //Hindi gamit
            insertAcct(conn, "doctor_accounts", "doctor1", "doctor123");
            insertAcct(conn, "doctor_accounts", "doctor2", "doctor1234");

            insertAcct(conn, "receptionist_accounts", "receptionist1", "reception123");
            insertAcct(conn, "receptionist_accounts", "receptionist2", "reception123");

            System.out.println("Admin, Doctor, and Receptionist accounts added successfully.");
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    private static void insertAcct(Connection conn, String tableName, String username, String password) throws Exception {
        String sql = "INSERT INTO " + tableName + " (username, password) VALUES (?, ?)";
        try(PreparedStatement pst = conn.prepareStatement(sql)){
            pst.setString(1, username);
            pst.setString(2, password);
            pst.executeUpdate();
        }
    }
}
