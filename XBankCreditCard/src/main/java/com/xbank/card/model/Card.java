package com.xbank.card.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.xbank.card.CardStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Getter
@Setter
@ToString
public class Card {
    private Long cardNum;
    private String ownerName;
    private Integer cvv;
    private LocalDate expireDate;
    private Double creditLimit;

    @JsonProperty("APR")
    private Double APR;

    private Integer statementDate;
    private Integer gracePeriod;
    private CardStatus status;
    private Double balance;

}