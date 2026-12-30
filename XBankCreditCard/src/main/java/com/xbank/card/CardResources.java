package com.xbank.card;

import com.xbank.card.common.DBUtils;
import com.xbank.card.common.JSONUtils;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.awt.*;
import java.io.StringReader;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Path("/cards")
public class CardResources {
    private static final List<String> USER_COLS = List.of("id",
            "cardnum",
            "ownername",
            "cvv",
            "expiredate",
            "creditlimit",
            "apr",
            "statementdate",
            "graceperiod",
            "status",
            "balance");


    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllCards() {
        String get = "SELECT * FROM cards";
        List<Map<String, Object>> users = DBUtils.query(get, USER_COLS);
        return Response.status(200).entity(JSONUtils.getJsonString(users)).build();
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    public Response createCard(String body) {
        JsonReader reader = Json.createReader(new StringReader(body));
        JsonObject jsonObject = reader.readObject();

        String cardNumString = JSONUtils.getStringValue(jsonObject, "cardnum"); //auto generate?
        if (cardNumString == null) return Response.status(400).entity("no cardnum").build();
        long cardNum = Long.parseLong(cardNumString);

        String ownerName = JSONUtils.getStringValue(jsonObject, "ownername");
        if (ownerName == null) return Response.status(400).entity("no ownername").build();

        String creditLimitString = JSONUtils.getStringValue(jsonObject, "creditlimit");
        if (creditLimitString == null) return Response.status(400).entity("no creditlimit").build();
        double creditLimit = Double.parseDouble(creditLimitString);

        String aprString = JSONUtils.getStringValue(jsonObject, "apr");
        if (aprString == null) return Response.status(400).entity("no apr").build();
        double apr = Double.parseDouble(aprString);

        Random rand = new Random(cardNum);
        int cvv = 100 + rand.nextInt(900);

        Map<String, Object> userObj = DBUtils.getItemInDB("cards", USER_COLS, "cardNum", cardNumString);
        if (userObj != null) {
            return Response.status(400).entity("user exist").build();
        }
        String post = """
                INSERT INTO cards(cardnum, ownername, cvv, creditlimit, apr)
                VALUES
                (?, ?, ?, ?, ?)
                """;
        List<Object> insertVal = List.of(cardNum, ownerName, cvv, creditLimit, apr);

        try {
            DBUtils.runSQL(post, insertVal);
        } catch (java.lang.RuntimeException e) {
            return Response.status(404).entity("enter a valid user").build();
        }
        return Response.status(201).entity("SUCESSFUL").build();
    }

    @GET
    @Path("/id/{id}")
    public Response getCardByID(@PathParam("id") String id) throws SQLException {
        Map<String, Object> user = DBUtils.getItemInDB("cards", USER_COLS, "id", id);
        if (user == null) {
            return Response.status(404).entity("card id not found").build();
        }

        return Response.status(200).entity(JSONUtils.getJsonString(user)).type(MediaType.APPLICATION_JSON).build();
    }

    @GET
    @Path("/cardnum/{id}")
    public Response getCardByNum(@PathParam("id") String id) throws SQLException {
        Map<String, Object> user = DBUtils.getItemInDB("cards", USER_COLS, "cardnum", id);
        if (user == null) {
            return Response.status(404).entity("card num not found").build();
        }

        return Response.status(200).entity(JSONUtils.getJsonString(user)).type(MediaType.APPLICATION_JSON).build();
    }


    @DELETE
    @Path("/id/{id}")
    public Response deleteCardByID(@PathParam("id") String id) throws SQLException {
        Map<String, Object> user = DBUtils.getItemInDB("cards", USER_COLS, "id", id);
        if (user == null) {
            return Response.status(404).entity("id not found").build();
        }

        String post = """
                DELETE FROM cards
                    WHERE id = ?
                """;

        List<Object> idList = List.of(Long.parseLong(id));
        DBUtils.runSQL(post, idList);
        return Response.status(200).entity("success").type(MediaType.APPLICATION_JSON).build();
    }

    @DELETE
    @Path("/cardnum/{id}")
    public Response deleteCardByNum(@PathParam("id") String id) throws SQLException {
        Map<String, Object> user = DBUtils.getItemInDB("cards", USER_COLS, "cardnum", id);
        if (user == null) {
            return Response.status(404).entity("id not found").build();
        }

        String post = """
                DELETE FROM cards
                    WHERE cardnum = ?
                """;

        List<Object> idList = List.of(Long.parseLong(id));
        DBUtils.runSQL(post, idList);
        return Response.status(200).entity("success").type(MediaType.APPLICATION_JSON).build();
    }

    @PATCH
    @Path("/cardnum/{id}")
    public Response updateByNum(@PathParam("id") Long id, String body){
        Map<String, Object> map = JSONUtils.jsonToMap(body);
        for(Map.Entry<String, Object> entry : map.entrySet()){
            List<Object> input = List.of(entry.getValue(), id);
            String sql = String.format("""
                    UPDATE cards
                    SET %s = ?
                    WHERE cardnum = ?
                    """, entry.getKey());
            DBUtils.runSQL(sql, input);
        }
        return Response.status(200).entity("success").type(MediaType.APPLICATION_JSON).build();
    }


}
