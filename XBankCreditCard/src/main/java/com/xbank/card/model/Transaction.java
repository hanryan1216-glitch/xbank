package com.xbank.card.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.OffsetDateTime;

@Getter
@Setter
@ToString
public class Transaction {
    private Integer id;
    private Boolean status;
    private Long cardNum;
    private OffsetDateTime time;
    private String type;
    private Long amount;
}
