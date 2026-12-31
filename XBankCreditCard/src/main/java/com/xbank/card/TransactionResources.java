package com.xbank.card;

import com.xbank.card.common.DBUtils;
import com.xbank.card.common.JSONUtils;
import com.xbank.card.common.TABLE_COL;
import com.xbank.card.model.Transaction;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/trans")
@Produces(MediaType.APPLICATION_JSON)
public class TransactionResources {

    @GET
    public Response getAllTransactions() {
        String get = "SELECT * FROM transactions";
        List<Map<String, Object>> transcations = DBUtils.query(get, TABLE_COL.TRANSACTION_COL);
        return Response.status(200).entity(JSONUtils.getJsonString(transcations)).build();
    }

    @POST
    public Response updateByNum(Transaction transaction) {

        if (!checkAndSetDefaultValue(transaction)) return Response.status(400).entity("invalid").build();
        Type method = Type.valueOf(transaction.getType());
        transaction.setStatus(true);

        List<Object> input = List.of(transaction.getAmount(), transaction.getCardNum(), transaction.getStatus(), transaction.getCardNum(),
                transaction.getStatus(), transaction.getAmount());
        String sqlCards;

        switch (method) {
            case SPEND -> {
                Map<String, Object> card = DBUtils.getItemInDB("cards", TABLE_COL.CARD_COL, "cardNum", transaction.getCardNum());

                double creditLimit = (double) card.get("creditLimit");
                double balance = (double) card.get("balance");
//date, cactive stolen frozen

                if ((balance + transaction.getAmount()) > creditLimit) {
                    return Response.status(400).entity("exceed credit limit").build();
                }

                sqlCards = """
                            BEGIN;
                            UPDATE cards
                            SET "balance" = "balance" + ?
                            WHERE "cardNum" = ?;
                        
                            INSERT INTO transactions("status",  "cardNum", "type", "amount")
                            VALUES
                            (?, ?, ?, ?);
                            COMMIT;
                        """;

            }
            case PAY -> {
                sqlCards = """
                            BEGIN;
                            UPDATE cards
                            SET "balance" = "balance" - ?
                            WHERE "cardNum" = ?;
                        
                            INSERT INTO transactions("status",  "cardNum", "type", "amount")
                            VALUES
                            (?, ?, ?, ?);
                            COMMIT;
                        """;
            }
            default -> throw new IllegalStateException("Unexpected value: " + method);
        }

        try {
            DBUtils.runSQL(sqlCards, input);
        } catch (Exception e) {
            return Response.status(400).entity("double check").build();
        }
        return Response.status(200).entity("success").type(MediaType.APPLICATION_JSON).build();
    }

    private static boolean checkAndSetDefaultValue(Transaction transaction) {
        if (transaction.getCardNum() == null) return false;
        if (transaction.getType() == null) return false;
        if (transaction.getAmount() == null) return false;
        return true;
    }
}
