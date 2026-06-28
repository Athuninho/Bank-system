package ASimulatorSystem.util;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import ASimulatorSystem.db.Conn;

public class FeeCalculator {
    
    public static BigDecimal calculateMPesaFee(BigDecimal amount) {
        if (amount == null) return BigDecimal.ZERO;
        
        Conn c = new Conn();
        try {
            String query = "SELECT fee FROM mpesa_tariffs WHERE min_amount <= ? AND max_amount >= ?";
            PreparedStatement pst = c.c.prepareStatement(query);
            pst.setBigDecimal(1, amount);
            pst.setBigDecimal(2, amount);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getBigDecimal("fee");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }
    
    public static BigDecimal calculatePesaLinkFee(BigDecimal amount) {
        if (amount == null) return BigDecimal.ZERO;
        if (amount.compareTo(new BigDecimal("999999")) <= 0) {
            return new BigDecimal("50.00");
        }
        return BigDecimal.ZERO;
    }
}
