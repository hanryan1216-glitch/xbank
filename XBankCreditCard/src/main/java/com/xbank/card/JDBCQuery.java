package com.xbank.card;
import com.xbank.card.common.Constants;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JDBCQuery {

    public List<Map<String, Object>> query(String querySQL, List<String> columns) {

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


}
