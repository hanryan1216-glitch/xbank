package com.xbank.card;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.*;
import java.util.List;
import java.util.Map;


@Path("/users")
public class UserResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllUsers(){
        String get = """
                SELECT * FROM users
                """;

        List<String> list = List.of("name", "first_name", "last_name", "email", "address");
        JDBCQuery query = new JDBCQuery();
        List<Map<String, Object>> users = query.query(get, list);
        String toReturn = "[";
        for(int i = 0; i < users.size(); ++i) {
            Map<String, Object> user = users.get(i);
            if(i != 0){
                toReturn += ",";
            }
            toReturn += String.format( """
                {
                  "name" : "%s",
                  "first_name" : "%s",
                  "last_name" :  "%s",
                  "email" : "%s",
                  "home_address" : "%s"
                }
                
                """, user.get("name"), user.get("first_name"), user.get("last_name"), user.get("email"), user.get("address"));
        }
        toReturn += "]";
        return Response.status(200).entity(toReturn).build();
    }



    @GET
    @Path("/{id}")
    public Response getUser(@PathParam("id") String id) throws SQLException {
        String get = String.format("""
                SELECT * FROM users 
                WHERE name = '%s'
                """, id);

        List<String> list = List.of("name", "first_name", "last_name", "email", "address");
        JDBCQuery query = new JDBCQuery();
        List<Map<String, Object>> users = query.query(get, list);
        if(users.isEmpty()){
            return Response.status(404).entity("user not found").build();
        }

        Map<String, Object> user = users.getFirst();

        String toReturn = String.format( """
                {
                  "name" : "%s",
                  "first_name" : "%s",
                  "last_name" :  "%s",
                  "email" : "%s",
                  "home_address" : "%s"
                }
                """, user.get("name"), user.get("first_name"), user.get("last_name"), user.get("email"), user.get("address"));

        return Response.status(200).entity(toReturn).type(MediaType.APPLICATION_JSON).build();
    }



}