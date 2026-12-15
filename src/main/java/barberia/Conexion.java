package barberia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    public static Connection conectar() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/barberia?serverTimezone=UTC";
        String usuario = "root";
        String clave = "";
        return DriverManager.getConnection(url, usuario, clave);
    }
}
