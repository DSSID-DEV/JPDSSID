package com.dssid.dev.database;

import com.dssid.dev.config.database.Persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public interface MyConnection {

    public PreparedStatement createConnection(String sql) throws SQLException;

    public ResultSet executeQuery(PreparedStatement ps) throws SQLException;

    Connection openConnection(Persistence banco) throws SQLException;
}