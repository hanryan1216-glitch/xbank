package com.xbank.card;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.sql.*;

@Path("/users")
public class UserResource {

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public String hello(@PathParam("id") String id) throws SQLException {



        System.out.println("loading user " + id);
        return """
                {
                  "name" : "ryanhan",
                  "first_name" : "Rui",
                  "last_name" :  "Han",
                  "email" : "im.ryanhan@gmail.com",
                  "address" : "20 Oshea"
                }
                """;
    }
}