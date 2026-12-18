package DAO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConectaDAO {

    private static final String URL = "jdbc:mysql://localhost:3306/mercearia";
    private static final String USUARIO = "root";
    private static final String SENHA = System.getenv("MYSQL_SENHA");

    public Connection connectDB() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
