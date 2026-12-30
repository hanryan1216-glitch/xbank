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
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Path("/cards")
public class CardResources {
    private static final List<String> CARD_COL = List.of(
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
        List<Map<String, Object>> users = DBUtils.query(get, CARD_COL);
        return Response.status(200).entity(JSONUtils.getJsonString(users)).build();
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    public Response createCard(String body) {
        JsonReader reader = Json.createReader(new StringReader(body));
        JsonObject jsonObject = reader.readObject();

        Long cardNum = JSONUtils.getValue(jsonObject, "cardnum");
        if (cardNum == null) return Response.status(400).entity("no cardnum").build();

        Map<String, Object> userObj = DBUtils.getItemInDB("cards", CARD_COL, "cardNum", cardNum);
        if (userObj != null) return Response.status(400).entity("user exist").build();

        String ownerName = JSONUtils.getValue(jsonObject, "ownername");
        if (ownerName == null) return Response.status(400).entity("no ownername").build();

        BigDecimal creditLimit = JSONUtils.getValue(jsonObject, "creditlimit");
        if (creditLimit == null) return Response.status(400).entity("no creditlimit").build();

        BigDecimal apr = JSONUtils.getValue(jsonObject, "apr");
        if (apr == null) return Response.status(400).entity("no apr").build();

        Random rand = new Random(cardNum);
        int cvv = 100 + rand.nextInt(900);

        LocalDate expiredate = null;
        String expiredateString = JSONUtils.getValue(jsonObject, "expiredate");
        if(expiredateString == null) {
            expiredate = LocalDate.now().plusYears(10);
        } else {
            expiredate = LocalDate.parse(expiredateString);
        }


        Integer statementdate = JSONUtils.getValue(jsonObject, "statementdate");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd");
        if (statementdate == null) statementdate = Integer.valueOf(LocalDate.now().format(formatter));

        Long graceperriodLong = JSONUtils.getValue(jsonObject, "graceperiod");
        if(graceperriodLong == null) graceperriodLong = 30L;
        Integer graceperriod = graceperriodLong.intValue();

        CardStatus cardStatus = CardStatus.ACTIVE;
        String status = JSONUtils.getValue(jsonObject, "status");
        if(status != null) cardStatus = CardStatus.valueOf(status);


        Integer balance = JSONUtils.getValue(jsonObject, "balance");
        if(balance == null) balance = 0;



        String post = """
                INSERT INTO cards("cardnum","ownername","cvv","expiredate","creditlimit","apr","statementdate","graceperiod","status","balance")
                VALUES
                (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;


        List<Object> insertVal = List.of(cardNum ,ownerName, cvv, expiredate, creditLimit, apr, statementdate, graceperriod, cardStatus.name(), balance);

        try {
            DBUtils.runSQL(post, insertVal);
        } catch (java.lang.RuntimeException e) {
            e.printStackTrace();
            return Response.status(404).entity("enter a valid user").build();
        }
        return Response.status(201).entity("SUCESSFUL").build();
    }




    @GET
    @Path("/{number}")
    public Response getCardByNum(@PathParam("number") Long number) throws SQLException {
        Map<String, Object> user = DBUtils.getItemInDB("cards", CARD_COL, "cardnum", number);
        if (user == null) {
            return Response.status(404).entity("card num not found").build();
        }

        return Response.status(200).entity(JSONUtils.getJsonString(user)).type(MediaType.APPLICATION_JSON).build();
    }


    @DELETE
    @Path("/{number}")
    public Response deleteCardByNum(@PathParam("number") Long number) throws SQLException {
        Map<String, Object> user = DBUtils.getItemInDB("cards", CARD_COL, "cardnum", number);
        if (user == null) {
            return Response.status(404).entity("id not found").build();
        }

        String post = """
                DELETE FROM cards
                    WHERE cardnum = ?
                """;

        List<Object> idList = List.of(number);
        DBUtils.runSQL(post, idList);
        return Response.status(200).entity("success").type(MediaType.APPLICATION_JSON).build();
    }

    @PATCH
    @Path("/{number}")
    public Response updateByNum(@PathParam("number") Long number, String body){
        Map<String, Object> map = JSONUtils.jsonToMap(body);
        for(Map.Entry<String, Object> entry : map.entrySet()){
            List<Object> input = List.of(entry.getValue(), number);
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
