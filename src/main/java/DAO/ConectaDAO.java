package DAO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConectaDAO {
    // Propriedades Java permitem usar um banco isolado durante os testes.
    private static String config(String nome, String padrao) {
        return System.getProperty(nome, System.getenv().getOrDefault(nome, padrao));
    }

    public Connection connectDB() throws SQLException {
        return DriverManager.getConnection(
                config("MYSQL_URL", "jdbc:mysql://localhost:3306/mercearia_web?serverTimezone=America/Sao_Paulo"),
                config("MYSQL_USUARIO", "root"), config("MYSQL_SENHA", ""));
    }
}
