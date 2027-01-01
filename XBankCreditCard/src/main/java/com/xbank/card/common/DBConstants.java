package com.xbank.card.common;

import java.util.List;

public class DBConstants {

    public static final String TABLE_CARDS = "cards";
    public static final String TABLE_TRANS = "transactions";
    public static final String TABLE_USERS = "users";


    public static final List<String> TRANSACTION_COL = List.of(
            "id",
            "status",
            "cardNum",
            "time",
            "type",
            "amount");
    public static final List<String> CARD_COL = List.of(
            "cardNum",
            "ownerName",
            "cvv",
            "expireDate",
            "creditLimit",
            "APR",
            "statementDate",
            "gracePeriod",
            "status",
            "balance");
    public static final List<String> USER_COL = List.of("name", "firstName", "lastName", "email", "address");

}
