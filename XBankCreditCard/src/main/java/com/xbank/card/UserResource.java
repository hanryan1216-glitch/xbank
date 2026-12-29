package com.xbank.card;

import com.xbank.card.common.Constants;
import com.xbank.card.common.JSONUtils;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.StringReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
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

        return Response.status(200).entity(JSONUtils.getJsonString(users)).build();
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    public Response createUser(String body) {
        JsonReader reader = Json.createReader(new StringReader(body));
        JsonObject jsonObject = reader.readObject();

        String username = JSONUtils.getStringValue(jsonObject, "name");
        if (username == null) return Response.status(400).entity("no name").build();

        String firstName = JSONUtils.getStringValue(jsonObject, "first_name");
        if (firstName == null) return Response.status(400).entity("no name").build();

        String lastName = JSONUtils.getStringValue(jsonObject, "last_name");
        if (lastName == null) return Response.status(400).entity("no name").build();

        String email = JSONUtils.getStringValue(jsonObject, "email");
        String address = JSONUtils.getStringValue(jsonObject, "address");

        Map<String, Object> userObj = getUserInDB(username);
        if (userObj != null) {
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

            con = DriverManager.getConnection(Constants.JDBC_URL, Constants.JDBC_USER, Constants.JDBC_PASS);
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

        return Response.status(200).entity(JSONUtils.getJsonString(user)).type(MediaType.APPLICATION_JSON).build();
    }


    @DELETE
    @Path("/{id}")
    public Response deleteUser(@PathParam("id") String id) throws SQLException {
        Map<String, Object> user = getUserInDB(id);
        if (user == null) {
            return Response.status(404).entity("user not found").build();
        }

        String post = """
                DELETE FROM users
                    WHERE name = ?
                """;

        Connection con = null;
        PreparedStatement stmt = null;
        try {
            Class.forName("org.postgresql.Driver");

            con = DriverManager.getConnection(Constants.JDBC_URL, Constants.JDBC_USER, Constants.JDBC_PASS);
            stmt = con.prepareStatement(post);

            stmt.setString(1, id);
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
        return Response.status(200).entity("success").type(MediaType.APPLICATION_JSON).build();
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

}