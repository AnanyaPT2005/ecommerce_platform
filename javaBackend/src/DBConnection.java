// import java.sql.*;

// import javax.swing.table.DefaultTableModel;

// public class DBConnection {

//     public static Connection getConnection() {
//         try {
//             Class.forName("com.mysql.cj.jdbc.Driver"); // IMPORTANT
//             System.out.println("DBConnection WORKING");

//             return DriverManager.getConnection(
//                     "jdbc:mysql://localhost:3306/ecommerce",
//                     "root",
//                     "MYSQL@2027job");
//         } catch (Exception e) {
//             e.printStackTrace();
//             return null;
//         }
//     }

// }

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection getConnection() {
        Connection con = null;

        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // DB connection
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/ecommerce?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
                    "root",
                    "MYSQL@2027job");

            System.out.println(" DB CONNECTED SUCCESSFULLY");

        } catch (Exception e) {
            System.out.println(" DB CONNECTION FAILED");
            e.printStackTrace();
        }
        System.out.println("DB CONNECTION CALLED");

        return con;
    }
}