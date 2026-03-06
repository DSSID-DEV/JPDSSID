package com.dssid.dev.database.impl;

import com.dssid.dev.config.database.Persistence;
import com.dssid.dev.database.MyConnection;

import java.sql.*;

public class PostgreSQLMyConnection implements MyConnection {

    private static final String URL = "jdbc:postgresql://localhost:3324/cardapio";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "senha123";

    @Override
    public PreparedStatement createConnection(String sql) throws SQLException {
        return null;
    }

    @Override
    public ResultSet executeQuery(PreparedStatement ps) throws SQLException {
        return null;
    }

    @Override
    public Connection openConnection(Persistence banco) throws SQLException {
        return null;
    }
}
