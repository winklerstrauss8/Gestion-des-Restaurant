package projet.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnexionDB {
    private ConnexionDB(){}

    public static Connection getConnection() throws SQLException {
        DatabaseConfig.warnIfInsecureDefaults();
        return DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUser(),
                DatabaseConfig.getPassword()
        );
    }
}
