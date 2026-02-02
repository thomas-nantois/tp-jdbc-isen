package fr.isen.java2.db.daos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.sql.DataSource;
import java.io.PrintWriter;
import java.util.logging.Logger;

public class DataSourceFactory {

    private static DataSource dataSource;

    public static DataSource getDataSource() {
        if (dataSource == null) {
            // Implémentation anonyme de DataSource utilisant DriverManager pour le Bonus 1
            dataSource = new DataSource() {
                @Override
                public Connection getConnection() throws SQLException {
                    return DriverManager.getConnection("jdbc:sqlite:sqlite.db");
                }
                // Les autres méthodes de l'interface peuvent rester vides ou jeter des exceptions
                @Override public Connection getConnection(String u, String p) throws SQLException { return getConnection(); }
                @Override public PrintWriter getLogWriter() { return null; }
                @Override public void setLogWriter(PrintWriter out) {}
                @Override public void setLoginTimeout(int seconds) {}
                @Override public int getLoginTimeout() { return 0; }
                @Override public Logger getParentLogger() { return null; }
                @Override public <T> T unwrap(Class<T> iface) { return null; }
                @Override public boolean isWrapperFor(Class<?> iface) { return false; }
            };
        }
        return dataSource;
    }
}