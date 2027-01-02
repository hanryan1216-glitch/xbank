package com.xbank.card.http;

import com.google.common.base.Strings;
import com.xbank.card.common.DBUtils;
import com.xbank.card.common.DBConstants;
import com.xbank.card.model.User;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Slf4j
public class UserResource {
    @GET
    public static Response getAllUsers() {
        String get = "SELECT * FROM users";
        List<Map<String, Object>> records = DBUtils.query(get, DBConstants.USER_COL);

        List<User> users = new ArrayList<>();
        for(Map<String, Object> record: records) {
            users.add(createUser(record));
        }
        log.warn("return {} users", users.size());

        return Response.status(200).entity(users).build();
    }

    @POST
    public Response createUser(User user) {
        if(!checkAndSetDefaultValue(user))
            return Response.status(400).entity("invalid req").build();

        Map<String, Object> userObj = DBUtils.getItemInDB("users", DBConstants.USER_COL, "name", user.getName());
        if (userObj != null) {
            log.warn("User {} already exist", user.getName());
            return Response.status(400).entity("user exist").build();
        }

        String post = """
                INSERT INTO users("name", "firstName", "lastName", "email", "address")
                VALUES
                (?, ?, ?, ?, ?)
                """;
        List<Object> insertVal = List.of(user.getName(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getAddress());
        DBUtils.runSQL(post, insertVal);

        return Response.status(201).entity("SUCESSFUL").build();
    }

    @GET
    @Path("/{id}")
    public Response getUser(@PathParam("id") String id) {
        Map<String, Object> record = DBUtils.getItemInDB("users", DBConstants.USER_COL, "name", id);
        if (record == null) {
            return Response.status(404).entity("user not found").build();
        }

        User user = createUser(record);
        return Response.status(200).entity(user).build();
    }


    @DELETE
    @Path("/{id}")
    public Response deleteUser(@PathParam("id") String id) {
        Map<String, Object> user = DBUtils.getItemInDB("users", DBConstants.USER_COL, "name", id);
        if (user == null) {
            return Response.status(404).entity("user not found").build();
        }

        String post = """
                DELETE FROM users
                    \"WHERE\" name = ?
                """;

        List<Object> idList = List.of(id);
        DBUtils.runSQL(post, idList);
        return Response.status(200).entity("success").build();
    }

    private boolean checkAndSetDefaultValue(User user) {
        if (Strings.isNullOrEmpty(user.getName())) return false;
        if (Strings.isNullOrEmpty(user.getFirstName())) return false;
        if (Strings.isNullOrEmpty(user.getLastName())) return false;

        if(user.getEmail() == null) user.setEmail("");
        if(user.getAddress() == null) user.setAddress("");

        return true;
    }

    private static User createUser(Map<String, Object> record) {
        User user = new User();
        user.setName((String) record.get("name"));
        user.setAddress((String) record.get("address"));
        user.setEmail((String) record.get("email"));
        user.setFirstName((String) record.get("firstName"));
        user.setLastName((String) record.get("lastName"));
        return user;
    }

}