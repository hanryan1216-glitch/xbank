package com.xbank.card.common;

import com.xbank.card.UserResource;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DBUtils {
    public static List<Map<String, Object>> query(String querySQL, List<String> columns) {

        String url = Constants.JDBC_URL;
        String user = Constants.JDBC_USER;
        String password = Constants.JDBC_PASS;


        Connection con = null;
        Statement stmt = null;
        ResultSet rs = null;

        List<Map<String, Object>> result = new ArrayList<>();

        try {
            Class.forName("org.postgresql.Driver");

            // 2. Establish Connection
            con = DriverManager.getConnection(url, user, password);

            // 3. Create Statement
            stmt = con.createStatement();

            // 4. Execute QueryO
            rs = stmt.executeQuery(querySQL);

            // 5. Process Results
            while (rs.next()) {
                Map<String, Object> record = new HashMap<>();
                for(String column: columns) {
                    record.put(column, rs.getObject(column));
                }
                result.add(record);
            }

            // 6. Close resources
            return result;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            if(rs != null) {
                try {
                    rs.close();
                } catch(SQLException ex){
                    ex.printStackTrace();
                }
            }

            if(stmt != null) {
                try {
                    stmt.close();
                } catch(SQLException ex){
                    ex.printStackTrace();
                }
            }


            if(con != null) {
                try {
                    con.close();
                } catch(SQLException ex){
                    ex.printStackTrace();
                }
            }
        }
    }

//    public static Map<String, Object> getItemInDB(String db,List<String> USER_COLS, String colName, String name) {
//
//        String get = String.format("""
//                SELECT * FROM %s
//                WHERE %s = '%s'
//                """, db, colName, name);
//
//        List<Map<String, Object>> users = query(get, USER_COLS);
//        if (users.isEmpty()) {
//            return null;
//        }
//        return users.getFirst();
//    }

    public static Map<String, Object> getItemInDB(String db,List<String> USER_COLS, String colName, Object name) {

        String get = String.format("""
                SELECT * FROM %s
                WHERE \"%s\" = ?
                """, db, colName);

            Connection con = null;
            PreparedStatement stmt = null;
            try {
                Class.forName("org.postgresql.Driver");

                con = DriverManager.getConnection(Constants.JDBC_URL, Constants.JDBC_USER, Constants.JDBC_PASS);
                stmt = con.prepareStatement(get);
                stmt.setObject(1, name);
                ResultSet rs = stmt.executeQuery();

                if(!rs.next()) return null;
                Map<String, Object> map = new HashMap<>();

                for(String column: USER_COLS) {
                    map.put(column, rs.getObject(column));
                }
                return map;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            } finally {
                if (stmt != null) {
                    try {
                        stmt.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }

                }

                if (con != null) {
                    try {
                        con.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            }


    }

    public static void runSQL(String post) {
        runSQL(post, List.of());
    }



    public static void runSQL(String post, List<Object> insertVal) {
        Connection con = null;
        PreparedStatement stmt = null;
        try {
            Class.forName("org.postgresql.Driver");

            con = DriverManager.getConnection(Constants.JDBC_URL, Constants.JDBC_USER, Constants.JDBC_PASS);
            stmt = con.prepareStatement(post);

            for(int i = 1; i <= insertVal.size(); ++i){
                stmt.setObject(i, insertVal.get(i - 1));
            }

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        } finally {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }

            }

            if (con != null) {
                try {
                    con.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
