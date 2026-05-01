package com.banking.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Transaction {
    private int id;
    private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
    private Timestamp transactionDate;

    public Transaction(int id, String fromAccount, String toAccount, BigDecimal amount, Timestamp transactionDate) {
        this.id = id;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.transactionDate = transactionDate;
    }

    public int getId() { return id; }
    public String getFromAccount() { return fromAccount; }
    public String getToAccount() { return toAccount; }
    public BigDecimal getAmount() { return amount; }
    public Timestamp getTransactionDate() { return transactionDate; }
}
