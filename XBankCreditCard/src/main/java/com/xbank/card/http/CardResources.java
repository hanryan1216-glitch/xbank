package com.xbank.card.http;

import com.xbank.card.common.Constants;
import com.xbank.card.common.DBUtils;
import com.xbank.card.common.DBConstants;
import com.xbank.card.db.Connection;
import com.xbank.card.db.ConnectionManager;
import com.xbank.card.model.Card;
import com.xbank.card.model.CardStatus;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Path("/cards")
@Produces(MediaType.APPLICATION_JSON)
public class CardResources {

    @GET
    public Response getAllCards() {
        try (com.xbank.card.db.Connection conn = ConnectionManager.create()) {
            String get = "SELECT * FROM cards";
            List<Map<String, Object>> records = DBUtils.query(conn.getRealConnection(), get, DBConstants.CARD_COL);

            List<Card> cards = new ArrayList<>();
            for (Map<String, Object> record : records) {
                cards.add(createCard(record));
            }

            return Response.status(200).entity(cards).build();
        }
    }

    @POST
    public Response createCard(Card card) {
        try (Connection conn = ConnectionManager.create()) {

            if (!checkAndSetDefaultValue(card))
                return Response.status(400).entity("invalid request").build();

            Map<String, Object> record = DBUtils.getItemInDB(conn.getRealConnection(), DBConstants.TABLE_CARDS, DBConstants.CARD_COL, "cardNum", card.getCardNum());
            if (record != null)
                return Response.status(400).entity("card exist").build();

            Map<String, Object> userRecord = DBUtils.getItemInDB(conn.getRealConnection(), DBConstants.TABLE_USERS, DBConstants.USER_COL, "name", card.getOwnerName());
            if (userRecord == null) {
                return Response.status(404).entity("user not found").build();
            }

            String post = """
                    INSERT INTO cards("cardNum","ownerName","cvv","expireDate","creditLimit","APR","statementDate","gracePeriod","status","balance")
                    VALUES
                    (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """;

            System.out.println(card);
            List<Object> insertVal = List.of(card.getCardNum(), card.getOwnerName(), card.getCvv(), card.getExpireDate(), card.getCreditLimit(), card.getAPR(), card.getStatementDate(), card.getGracePeriod(), card.getStatus().toString(), card.getBalance());

            try {
                DBUtils.runSQL(conn.getRealConnection(), post, insertVal);
            } catch (java.lang.RuntimeException e) {
                e.printStackTrace();
                return Response.status(404).entity("enter a valid user").build();
            }
            return Response.status(201).entity("SUCESSFUL").build();
        }
    }


    @GET
    @Path("/{number}")
    public Response getCard(@PathParam("number") Long number) throws SQLException {

        try (Connection conn = ConnectionManager.create()) {


            Map<String, Object> record = DBUtils.getItemInDB(conn.getRealConnection(), "cards", DBConstants.CARD_COL, "cardnum", number);
            if (record == null) {
                return Response.status(404).entity("card num not found").build();
            }

            Card card = createCard(record);
            return Response.status(200).entity(card).build();
        }
    }


    @DELETE
    @Path("/{number}")
    public Response deleteCardByNum(@PathParam("number") Long number) throws SQLException {
        try (Connection conn = ConnectionManager.create()) {

            Map<String, Object> user = DBUtils.getItemInDB(conn.getRealConnection(), "cards", DBConstants.CARD_COL, "cardnum", number);
            if (user == null) {
                return Response.status(404).entity("id not found").build();
            }

            String post = """
                    DELETE FROM cards
                        WHERE "cardNum" = ?
                    """;

            List<Object> idList = List.of(number);
            DBUtils.runSQL(conn.getRealConnection(), post, idList);
            return Response.status(200).entity("success").build();
        }
    }

    @PATCH
    @Path("/{number}")
    public Response updateCard(@PathParam("number") Long number, Card card) {
        try (Connection conn = ConnectionManager.create()) {

            Map<String, Object> user = DBUtils.getItemInDB(conn.getRealConnection(), "cards", DBConstants.CARD_COL, "cardnum", number);
            if (user == null) {
                return Response.status(404).entity("id not found").build();
            }

            String post = """
                    UPDATE cards
                    SET "creditLimit", "status" = ?, ?
                    WHERE "cardNum" = ?
                    """;
            List<Object> insertVal = List.of(card.getCreditLimit(), card.getStatus(), number);
            DBUtils.runSQL(conn.getRealConnection(), post, insertVal);

            return Response.status(200).entity("success").build();
        }
    }

    private static boolean checkAndSetDefaultValue(Card card) {
        if (card.getCardNum() == null) return false;
        if (card.getOwnerName() == null) return false;
        if (card.getCreditLimit() == null) return false;
        if (card.getAPR() == null) return false;
        if (card.getBalance() != null) return false;
        if (card.getStatus() != null) return false;
        if (card.getCvv() != null) return false;

        if (card.getExpireDate() == null) card.setExpireDate(LocalDate.now().plusYears(Constants.DEFAULT_EXPIRY_YEARS));
        if (card.getStatementDate() == null) card.setStatementDate(Constants.DEFAULT_STATEMENT_DATE);
        if (card.getGracePeriod() == null) card.setGracePeriod(Constants.DEFAULT_GRACE_PERIOD);

        card.setBalance(0.0);
        card.setStatus(CardStatus.ACTIVE);
        Random rand = new Random(card.getCardNum());
        card.setCvv(100 + rand.nextInt(900));

        return true;
    }

    private static Card createCard(Map<String, Object> record) {
        Card card = new Card();
        card.setCardNum((Long) record.get("cardNum"));
        card.setOwnerName((String) record.get("ownerName"));
        card.setCvv((Integer) record.get("cvv"));
        card.setExpireDate(LocalDate.parse(record.get("expireDate").toString()));
        card.setCreditLimit((Double) record.get("creditLimit"));
        card.setAPR((Double) record.get("APR"));
        card.setStatementDate((Integer) record.get("statementDate"));
        card.setGracePeriod((Integer) record.get("gracePeriod"));
        card.setStatus(CardStatus.valueOf((String) record.get("status")));
        card.setBalance((Double) record.get("balance"));
        return card;
    }
}
