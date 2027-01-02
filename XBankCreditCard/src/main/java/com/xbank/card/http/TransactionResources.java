package com.xbank.card.http;

import com.xbank.card.common.DBUtils;
import com.xbank.card.common.DBConstants;
import com.xbank.card.db.Connection;
import com.xbank.card.db.ConnectionManager;
import com.xbank.card.model.Transaction;
import com.xbank.card.model.TransactionType;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Path("/trans")
@Produces(MediaType.APPLICATION_JSON)
public class TransactionResources {
    @GET
    public Response getTransactions() {
        try (Connection conn = ConnectionManager.create()) {

            String get = "SELECT * FROM transactions";
            List<Map<String, Object>> records = DBUtils.query(conn.getRealConnection(), get, DBConstants.TRANSACTION_COL);

            ArrayList<Transaction> trans = new ArrayList<>();
            for (Map<String, Object> record : records) {
                Transaction tran = createTransaction(record);
                trans.add(tran);
            }

            return Response.status(200).entity(trans).build();
        }
    }

    @GET
    @Path("/card/{num}")
    public Response getCardTransaction(@PathParam("num") Long number) {
        try (Connection conn = ConnectionManager.create()) {

            String sql = String.format("""
                    SELECT * FROM %s
                    WHERE "%s" = %d
                    """, DBConstants.TABLE_TRANS, "cardNum", number);

            List<Map<String, Object>> records = DBUtils.query(conn.getRealConnection(), sql, DBConstants.TRANSACTION_COL);

            ArrayList<Transaction> trans = new ArrayList();
            for (Map<String, Object> record : records) {
                Transaction tran = createTransaction(record);
                trans.add(tran);
            }
            return Response.status(200).entity(trans).build();
        }
    }

    @GET
    @Path("/{tid}")
    public Response getTransaction(@PathParam("tid") Long tid) {
        try (Connection conn = ConnectionManager.create()) {

            Map<String, Object> record = DBUtils.getItemInDB(conn.getRealConnection(), DBConstants.TABLE_TRANS, DBConstants.TRANSACTION_COL, "id", tid);
            if (record == null) {
                return Response.status(404).entity("tid not found").build();
            }

            Transaction transaction = createTransaction(record);
            return Response.status(200).entity(transaction).build();
        }
    }

    @POST
    public Response createTransaction(Transaction transaction) {
        try (Connection conn = ConnectionManager.create()) {

            Map<String, Object> card = checkAndSetDefaultValue(transaction, conn);
            if (card == null)
                return Response.status(400).entity("invalid").build();

            List<Object> input = List.of(transaction.getAmount(), transaction.getCardNum(), transaction.getStatus(), transaction.getCardNum(),
                    transaction.getStatus(), transaction.getAmount());
            String sqlCards;

            TransactionType transactionType = TransactionType.valueOf(transaction.getType());
            switch (transactionType) {
                case SPEND -> {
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
                default -> throw new IllegalStateException("Unexpected value: " + transactionType);
            }

            try {
                DBUtils.runSQL(conn.getRealConnection(), sqlCards, input);
            } catch (Exception e) {
                return Response.status(400).entity("double check").build();
            }
            return Response.status(200).entity("success").type(MediaType.APPLICATION_JSON).build();
        }
    }

    private static Map<String, Object> checkAndSetDefaultValue(Transaction transaction, Connection conn) {
        if (transaction.getCardNum() == null) return null;
        if (transaction.getType() == null) return null;
        if (transaction.getAmount() == null) return null;

        Map<String, Object> card = DBUtils.getItemInDB(conn.getRealConnection(), "cards", DBConstants.CARD_COL, "cardNum", transaction.getCardNum());
        if (card == null) return null;

        return card;
    }

    private static Transaction createTransaction(Map<String, Object> record) {
        Transaction trans = new Transaction();
        trans.setId((Integer) record.get("id"));

        trans.setStatus((Boolean) record.get("status"));
        trans.setCardNum((Long) record.get("cardNum"));

        Timestamp tp = (Timestamp) record.get("time");
        trans.setTime(tp.toInstant());

        trans.setType((String) record.get("type"));
        trans.setAmount((Double) record.get("amount"));
        trans.setStatus(true);
        return trans;
    }
}
