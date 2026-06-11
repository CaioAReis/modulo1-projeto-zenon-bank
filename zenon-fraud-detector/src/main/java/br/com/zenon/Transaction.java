package br.com.zenon;

import java.math.BigDecimal;

public record Transaction(
    int step,
    TransactionType type,
    BigDecimal amount,
    String nameOrig,
    BigDecimal oldBalanceOrg,
    BigDecimal newBalanceOrig,
    String nameDest,
    BigDecimal oldBalanceDest,
    BigDecimal newBalanceDest,
    byte isFraud,
    int isFlaggedFraud
) {}
