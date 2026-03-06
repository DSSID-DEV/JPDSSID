package com.dssid.dev.database.impl;

import com.dssid.dev.config.database.Persistence;
import com.dssid.dev.database.MyConnection;

import java.sql.*;

public class SQLConnection implements MyConnection {

    private static final String URL = "jdbc:oracle:thin:@//localhost:3346/cardapio";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "senha123";

    public SQLConnection() {
    }

    public PreparedStatement createConnection(String sql) throws SQLException {
//        var connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
//        return connection.prepareStatement(sql);
        return null;
    }

    public ResultSet executeQuery(PreparedStatement ps) throws SQLException {
        return ps.executeQuery();
    }

    @Override
    public Connection openConnection(Persistence banco) throws SQLException {
        return null;
    }

}
