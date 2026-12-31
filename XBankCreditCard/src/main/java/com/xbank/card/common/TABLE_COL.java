package com.xbank.card.common;

import java.util.List;

public class TABLE_COL {
    public static final List<String> TRANSACTION_COL = List.of(
            "status",
            "cardNum",
            "time",
            "type",
            "amount");
    public static final List<String> CARD_COL = List.of(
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
    public static final List<String> USER_COLS = List.of("name", "first_name", "last_name", "email", "address");
}
