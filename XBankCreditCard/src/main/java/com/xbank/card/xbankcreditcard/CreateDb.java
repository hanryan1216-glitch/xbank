package com.xbank.card.xbankcreditcard;

import java.sql.*;


public class CreateDb {
    static String url = "jdbc:postgresql://localhost:5432";
    static String user = "ryanhanrui";
    static String password = "hanrui123";

    static String create = """
            CREATE DATABASE XBank
            """;

    static String query = """
        CREATE TABLE users(
            id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
            name VARCHAR(100) NOT NULL,
            email VARCHAR(100) NOT NULL,
            address VARCHAR(100) NOT NULL
        );
    """;

    public static void main() throws SQLException {
        try (
                Connection conn1 = DriverManager.getConnection(url + "/school", user, password);
                Statement stmt = conn1.createStatement();
                stmt.executeQuery(create);
                Connection conn2 = DriverManager.getConnection(url + "/school", user, password);
                stmt.executeQuery(query);
        ) {

        }
        throw(SQLException ex){

        }
    }

    public CreateDb() throws SQLException {
        }
    }
}
