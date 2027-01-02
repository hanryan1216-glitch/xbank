package com.xbank.card.db;

import lombok.Getter;

import java.sql.SQLException;

public class Connection implements AutoCloseable {
    @Getter
    private java.sql.Connection realConnection = null;

    public Connection(java.sql.Connection con) {
        this.realConnection = con;
    }




    @Override
    public void close() {
        try {
            this.realConnection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
