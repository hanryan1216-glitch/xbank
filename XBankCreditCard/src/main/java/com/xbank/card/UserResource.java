package com.xbank.card;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.StringReader;
import java.sql.*;
import java.util.List;
import java.util.Map;


@Path("/users")
public class UserResource {
    private static final List<String> USER_COLS = List.of("name", "first_name", "last_name", "email", "address");

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllUsers() {
        String get = "SELECT * FROM users";

        JDBCQuery query = new JDBCQuery();
        List<Map<String, Object>> users = query.query(get, USER_COLS);
        StringBuilder toReturn = new StringBuilder().append("[");
        for (int i = 0; i < users.size(); ++i) {
            Map<String, Object> user = users.get(i);
            if (i != 0) {
                toReturn.append(",");
            }
            toReturn.append(getUserString(user));
        }
        toReturn.append("]");
        return Response.status(200).entity(toReturn.toString()).build();
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    public Response createUser(String body) {

        JsonReader reader = Json.createReader(new StringReader(body));
        JsonObject jsonObject = reader.readObject();

        String url = "jdbc:postgresql://localhost:5432/xbank";
        String user = "ryanhanrui";
        String password = "hanrui123";

        String username = jsonObject.getString("name");
        String firstName = jsonObject.getString("first_name");
        String lastName = jsonObject.getString("last_name");
        String email = jsonObject.getString("email");
        String address = jsonObject.getString("address");

        Map<String, Object> userObj = getUserInDB(username);
        if(userObj != null){
            return Response.status(400).entity("user exist").build();
        }
        String post = """
                INSERT INTO users(name, first_name, last_name, email, address)
                VALUES
                (?, ?, ?, ?, ?)
                """;

        Connection con = null;
        PreparedStatement stmt = null;
        try {
            Class.forName("org.postgresql.Driver");

            con = DriverManager.getConnection(url, user, password);
            stmt = con.prepareStatement(post);

            stmt.setString(1, username);
            stmt.setString(2, firstName);
            stmt.setString(3, lastName);
            stmt.setString(4, email);
            stmt.setString(5, address);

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

        return Response.status(201).entity("SUCESSFUL").build();
    }


    @GET
    @Path("/{id}")
    public Response getUser(@PathParam("id") String id) throws SQLException {
        Map<String, Object> user = getUserInDB(id);
        if (user == null) {
            return Response.status(404).entity("user not found").build();
        }

        return Response.status(200).entity(getUserString(user)).type(MediaType.APPLICATION_JSON).build();
    }

    private Map<String, Object> getUserInDB(String name) {
        String get = String.format("""
                SELECT * FROM users 
                WHERE name = '%s'
                """, name);

        JDBCQuery query = new JDBCQuery();
        List<Map<String, Object>> users = query.query(get, USER_COLS);
        if (users.isEmpty()) {
            return null;
        }
        return users.getFirst();
    }


    private String getUserString(Map<String, Object> user) {
        return String.format("""
                        {
                          "name" : "%s",
                          "first_name" : "%s",
                          "last_name" :  "%s",
                          "email" : "%s",
                          "home_address" : "%s"
                        }
                        
                        """, user.get("name"),
                user.get("first_name"),
                user.get("last_name"),
                user.get("email"),
                user.get("address"));
    }

}