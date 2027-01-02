package com.xbank.card.db;


import static com.xbank.card.common.Constants.*;

public class ConnectionManager {

    private static ConnectionFactory INSTANCE = new ConnectionFactory(JDBC_URL, JDBC_USER, JDBC_PASS);

    public static Connection create() {
        java.sql.Connection jconn =  INSTANCE.create();
        return new Connection(jconn);
    }

}
