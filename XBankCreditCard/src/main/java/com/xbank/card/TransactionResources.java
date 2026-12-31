package com.xbank.card;

import com.xbank.card.common.DBUtils;
import com.xbank.card.common.JSONUtils;
import com.xbank.card.common.TABLE_COL;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.StringReader;
import java.util.List;
import java.util.Map;

@Path("/trans")
public class TransactionResources {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllTransactions() {
        String get = "SELECT * FROM transactions";
        List<Map<String, Object>> transcations = DBUtils.query(get, TABLE_COL.TRANSACTION_COL);
        return Response.status(200).entity(JSONUtils.getJsonString(transcations)).build();
    }

    @POST
    public Response updateByNum(String body) {
        JsonReader reader = Json.createReader(new StringReader(body));
        JsonObject jsonObject = reader.readObject();

        Long cardNum = JSONUtils.getValue(jsonObject, "cardnum");
        if (cardNum == null) return Response.status(400).entity("no cardnum").build();

        String type = JSONUtils.getValue(jsonObject, "type");
        if (type == null) return Response.status(400).entity("no type").build();
        Type method = Type.valueOf(type);

        Double amount = JSONUtils.getValue(jsonObject, "amount");
        if (amount == null) return Response.status(400).entity("no amount").build();



        Boolean status = true;

        List<Object> input = List.of(amount, cardNum, status, cardNum, method.name(), amount);
        String sqlCards;

        switch (method) {
            case SPEND -> {

                double creditLimit = (double) DBUtils.getItemInDB("cards", TABLE_COL.CARD_COL, "cardnum", cardNum).get("creditlimit");
                double balance = (double) DBUtils.getItemInDB("cards", TABLE_COL.CARD_COL, "cardnum", cardNum).get("balance");
//date, cactive stolen frozen

                if((balance + amount) > creditLimit){
                    return Response.status(400).entity("exceed credit limit").build();
                }

                    sqlCards = """
                    BEGIN;
                    UPDATE cards
                    SET balance = balance + ?
                    WHERE cardnum = ?;
                
                    INSERT INTO transactions("status",  "cardnum", "type", "amount")
                    VALUES
                    (?, ?, ?, ?);
                    COMMIT;
                """;

            }
            case PAY -> {
                sqlCards = """
                    BEGIN;
                    UPDATE cards
                    SET balance = balance - ?
                    WHERE cardnum = ?;
                
                    INSERT INTO transactions("status",  "cardnum", "type", "amount")
                    VALUES
                    (?, ?, ?, ?);
                    COMMIT;
                """;
            }
            default -> throw new IllegalStateException("Unexpected value: " + method);
        }

        try {
            DBUtils.runSQL(sqlCards, input);
        }
        catch (Exception e) {
            return Response.status(400).entity("double check").build();
        }
        return Response.status(200).entity("success").type(MediaType.APPLICATION_JSON).build();
    }


}

