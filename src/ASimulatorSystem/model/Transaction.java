package ASimulatorSystem.model;

import java.math.BigDecimal;

public class Transaction {
    private String pin;
    private String date;
    private String type;
    private BigDecimal amount;
    private String transactionType;
    private String recipientRef;
    private BigDecimal feeCharged;
    private String narration;

    public Transaction(String pin, String date, String type, BigDecimal amount,
                       String transactionType, String recipientRef, BigDecimal feeCharged, String narration) {
        this.pin = pin;
        this.date = date;
        this.type = type;
        this.amount = amount;
        this.transactionType = transactionType;
        this.recipientRef = recipientRef;
        this.feeCharged = feeCharged;
        this.narration = narration;
    }

    public String getPin()             { return pin; }
    public String getDate()            { return date; }
    public String getType()            { return type; }
    public BigDecimal getAmount()      { return amount; }
    public String getTransactionType() { return transactionType; }
    public String getRecipientRef()    { return recipientRef; }
    public BigDecimal getFeeCharged()  { return feeCharged; }
    public String getNarration()       { return narration; }
}
