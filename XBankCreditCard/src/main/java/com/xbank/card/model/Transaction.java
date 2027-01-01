package com.xbank.card.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.Instant;


@Getter
@Setter
@ToString
public class Transaction {
    private Integer id;
    private Boolean status;
    private Long cardNum;
    private Instant time;
    private String type;
    private Double amount;
}
