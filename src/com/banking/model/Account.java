package com.banking.model;

import java.math.BigDecimal;

public class Account {
    private String accountNo;
    private String ownerName;
    private BigDecimal balance;
    private String password;

    public Account(String accountNo, String ownerName, BigDecimal balance, String password) {
        this.accountNo = accountNo;
        this.ownerName = ownerName;
        this.balance = balance;
        this.password = password;
    }

    public String getAccountNo() { return accountNo; }
    public String getOwnerName() { return ownerName; }
    public BigDecimal getBalance() { return balance; }
    public String getPassword() { return password; }
}
