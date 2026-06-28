package ASimulatorSystem.model;

public class Account {
    private String formNo;
    private String cardNumber;
    private String pin;
    private String name;
    private String county;
    private String accountType;

    public Account(String formNo, String cardNumber, String pin) {
        this.formNo = formNo;
        this.cardNumber = cardNumber;
        this.pin = pin;
    }

    public String getFormNo()     { return formNo; }
    public String getCardNumber() { return cardNumber; }
    public String getPin()        { return pin; }
    public String getName()       { return name; }
    public String getCounty()     { return county; }
    public String getAccountType(){ return accountType; }

    public void setName(String name)             { this.name = name; }
    public void setCounty(String county)         { this.county = county; }
    public void setAccountType(String accountType){ this.accountType = accountType; }
}
