package ASimulatorSystem.util;

import java.util.regex.Pattern;

public class Validator {
    
    // KRA PIN: A000000000X — validate with regex [A-Z]\d{9}[A-Z]
    private static final Pattern KRA_PIN_PATTERN = Pattern.compile("^[A-Z]\\d{9}[A-Z]$");
    
    // Safaricom number: ^(07[0-9]{8}|01[0-9]{8})$
    private static final Pattern SAFARICOM_PATTERN = Pattern.compile("^(07[0-9]{8}|01[0-9]{8})$");
    
    // Airtel number: ^07[368][0-9]{7}$
    private static final Pattern AIRTEL_PATTERN = Pattern.compile("^07[368][0-9]{7}$");
    
    // Telkom number: ^077[0-9]{7}$
    private static final Pattern TELKOM_PATTERN = Pattern.compile("^077[0-9]{7}$");

    public static boolean isValidKRAPin(String pin) {
        if (pin == null) return false;
        return KRA_PIN_PATTERN.matcher(pin.toUpperCase()).matches();
    }
    
    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;
        return SAFARICOM_PATTERN.matcher(phone).matches() || 
               AIRTEL_PATTERN.matcher(phone).matches() || 
               TELKOM_PATTERN.matcher(phone).matches();
    }

    public static boolean isValidAmount(String amountStr) {
        try {
            double amt = Double.parseDouble(amountStr.replace("KES ", "").replace(",", ""));
            return amt > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public static boolean isValidNationalID(String id) {
        if (id == null) return false;
        return id.matches("^\\d{7,8}$");
    }
    
    public static boolean isValidPassport(String id) {
        if (id == null) return false;
        return id.matches("^[A-Za-z][A-Za-z0-9]{6,8}$");
    }
    
    public static boolean isValidPIN(String pin) {
        if (pin == null) return false;
        return pin.matches("^\\d{4}$");
    }
}
