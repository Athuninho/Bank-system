package ASimulatorSystem.util;

import java.text.DecimalFormat;
import java.math.BigDecimal;

public class Formatter {
    
    private static final DecimalFormat KES_FORMAT = new DecimalFormat("KES #,##0.00");
    
    public static String formatKES(BigDecimal amount) {
        if (amount == null) return "KES 0.00";
        return KES_FORMAT.format(amount);
    }
    
    public static String formatKES(double amount) {
        return KES_FORMAT.format(amount);
    }
}
