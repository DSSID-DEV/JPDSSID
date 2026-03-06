package com.dssid.dev.database.impl;

import com.dssid.dev.config.database.Persistence;
import com.dssid.dev.database.MyConnection;

import java.sql.*;

public class MySQLConnection implements MyConnection {

    private String host;
    private String username;
    private String password;

    public MySQLConnection() {

    }

    public PreparedStatement createConnection(String sql) throws SQLException {
      //  var connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
      //  return connection.prepareStatement(sql);
        return null;
    }

    public ResultSet executeQuery(PreparedStatement ps) throws SQLException {
        return ps.executeQuery();
    }

    @Override
    public Connection openConnection(Persistence banco) throws SQLException {
        this.host = banco.getDatabase().getHost();
        this.username = banco.getDatabase().getCredencials().getUsername();
        this.password = banco.getDatabase().getCredencials().getPassword();
        return DriverManager.getConnection(host, username, password);
    }
}
