package com.xbank.card;

import com.xbank.card.common.Constants;
import com.xbank.card.common.DBUtils;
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
    public static Response getAllUsers() {
        String get = "SELECT * FROM users";

        List<Map<String, Object>> users = DBUtils.query(get, USER_COLS);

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
        if(email == null) email = "";
        String address = JSONUtils.getStringValue(jsonObject, "address");
        if(address == null) address = "";

        Map<String, Object> userObj = DBUtils.getItemInDB("users", USER_COLS, "name", "users");
        if (userObj != null) {
            return Response.status(400).entity("user exist").build();
        }

        String post = """
                INSERT INTO users(name, first_name, last_name, email, address)
                VALUES
                (?, ?, ?, ?, ?)
                """;
        List<Object> insertVal = List.of(username, firstName, lastName, email, address);

        DBUtils.runSQL(post, insertVal);

        return Response.status(201).entity("SUCESSFUL").build();
    }


    @GET
    @Path("/{id}")
    public Response getUser(@PathParam("id") String id) throws SQLException {
        Map<String, Object> user = DBUtils.getItemInDB("users", USER_COLS, "name", id);
        if (user == null) {
            return Response.status(404).entity("user not found").build();
        }

        return Response.status(200).entity(JSONUtils.getJsonString(user)).type(MediaType.APPLICATION_JSON).build();
    }


    @DELETE
    @Path("/{id}")
    public Response deleteUser(@PathParam("id") String id) throws SQLException {
        Map<String, Object> user = DBUtils.getItemInDB("users", USER_COLS, "name", id);
        if (user == null) {
            return Response.status(404).entity("user not found").build();
        }

        String post = """
                DELETE FROM users
                    WHERE name = ?
                """;

        List<Object> idList = List.of(id);
        DBUtils.runSQL(post, idList);
        return Response.status(200).entity("success").type(MediaType.APPLICATION_JSON).build();
    }


}