package com.xbank.card.common;

import com.xbank.card.db.ConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DBUtils {
    public static List<Map<String, Object>> query(Connection con, String querySQL, List<String> columns) {
        ResultSet rs = null;
        List<Map<String, Object>> result = new ArrayList<>();

        try (Statement stmt = con.createStatement()){
            rs = stmt.executeQuery(querySQL);

            while (rs.next()) {
                Map<String, Object> record = new HashMap<>();
                for (String column : columns) {
                    record.put(column, rs.getObject(column));
                }
                result.add(record);
            }
            return result;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }


    public static Map<String, Object> getItemInDB(Connection con, String db, List<String> USER_COLS, String colName, Object name) {

        String get = String.format("""
                SELECT * FROM %s
                WHERE \"%s\" = ?
                """, db, colName);

        ResultSet rs = null;
        try (PreparedStatement stmt = con.prepareStatement(get)){
            stmt.setObject(1, name);
            rs = stmt.executeQuery();

            if (!rs.next()) return null;
            Map<String, Object> map = new HashMap<>();

            for (String column : USER_COLS) {
                map.put(column, rs.getObject(column));
            }
            return map;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }

            }
        }
    }

    public static void runSQL(Connection con, String post, List<Object> insertVal) {

        try (PreparedStatement stmt = con.prepareStatement(post)){

            for (int i = 1; i <= insertVal.size(); ++i) {
                stmt.setObject(i, insertVal.get(i - 1));
            }

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
