package ASimulatorSystem.ui.components;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JButton;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FlowLayout;

public class NavBar extends JPanel {
    
    private JLabel nameLabel;
    private JLabel accountLabel;
    public RoundedButton logoutBtn;
    
    public NavBar(String name, String accountNum) {
        setLayout(new BorderLayout());
        setBackground(new Color(244, 246, 249)); // #F4F6F9
        
        String maskedAccount = accountNum != null && accountNum.length() > 4 ? 
            "****" + accountNum.substring(accountNum.length() - 4) : "****";
            
        nameLabel = new JLabel("Welcome, " + (name != null ? name : "User"));
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(new Color(26, 26, 46)); // #1A1A2E
        
        accountLabel = new JLabel("A/C: " + maskedAccount);
        accountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        accountLabel.setForeground(new Color(26, 26, 46));
        
        logoutBtn = new RoundedButton("Logout");
        logoutBtn.setFillColor(new Color(231, 76, 60)); // Red for logout
        
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        leftPanel.setOpaque(false);
        leftPanel.add(nameLabel);
        leftPanel.add(accountLabel);
        
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        rightPanel.setOpaque(false);
        rightPanel.add(logoutBtn);
        
        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.EAST);
    }
}
