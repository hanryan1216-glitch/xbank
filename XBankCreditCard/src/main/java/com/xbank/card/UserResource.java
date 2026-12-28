package com.xbank.card;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.sql.*;
import java.util.List;
import java.util.Map;


@Path("/users")
public class UserResource {

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public String getUser(@PathParam("id") String id) throws SQLException {
        String get = String.format("""
                SELECT * FROM users 
                WHERE name = '%s'
                """, id);

        List<String> list = List.of("name", "first_name", "last_name", "email", "address");
        JDBCQuery query = new JDBCQuery();
        List<Map<String, Object>> users = query.query(get, list);
        if(users.isEmpty()){
            throw new NotFoundException("user not found");
        }

        Map<String, Object> user = users.getFirst();

        return String.format( """
                {
                  "name" : "%s",
                  "first_name" : "%s",
                  "last_name" :  "%s",
                  "email" : "%s",
                  "address" : "%s"
                }
                """, user.get("name"), user.get("first_name"), user.get("last_name"), user.get("email"), user.get("address"));
    }
}