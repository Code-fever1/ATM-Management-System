package atm.gui;

import atm.controller.ATMSession;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Customer home menu — shows 6 transaction options + account info strip.
 */
public class CustomerMenuPanel extends JPanel implements Refreshable {

    private final MainFrame frame;
    private JLabel welcomeLabel;
    private JLabel cardLabel;
    private JLabel typeLabel;

    public CustomerMenuPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        add(makeTopBar(), BorderLayout.NORTH);
        add(makeButtonGrid(), BorderLayout.CENTER);
        add(makeBottomBar(), BorderLayout.SOUTH);
    }

    private JPanel makeTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(new EmptyBorder(18, 30, 18, 30));

        JLabel bank = new JLabel("🏦 ATM Management System");
        bank.setFont(new Font("SansSerif", Font.BOLD, 20));
        bank.setForeground(UIHelper.ACCENT_GOLD);

        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 0, 2));
        welcomeLabel = UIHelper.makeLabel("Welcome, User");
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        cardLabel = UIHelper.makeMuted("Card: —");
        typeLabel = UIHelper.makeMuted("Account: —");
        infoPanel.add(welcomeLabel);
        infoPanel.add(cardLabel);
        infoPanel.add(typeLabel);

        bar.add(bank, BorderLayout.WEST);
        bar.add(infoPanel, BorderLayout.EAST);
        return bar;
    }

    private JPanel makeButtonGrid() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBorder(new EmptyBorder(30, 50, 20, 50));

        JPanel grid = new JPanel(new GridLayout(2, 3, 20, 20));

        grid.add(makeMenuButton("💰", "Withdraw",      UIHelper.ACCENT_BLUE,  MainFrame.WITHDRAW));
        grid.add(makeMenuButton("📥", "Deposit",       UIHelper.ACCENT_GREEN, MainFrame.DEPOSIT));
        grid.add(makeMenuButton("💸", "Transfer",      new Color(120, 60, 220), MainFrame.TRANSFER));
        grid.add(makeMenuButton("📊", "Balance",       new Color(0, 180, 180), MainFrame.BALANCE));
        grid.add(makeMenuButton("📋", "Mini Statement",new Color(200, 110, 0), MainFrame.MINI_STMT));
        grid.add(makeMenuButton("🔐", "Change PIN",    new Color(180, 50, 100), MainFrame.CHANGE_PIN));

        wrapper.add(grid);
        return wrapper;
    }

    private JPanel makeMenuButton(String icon, String label, Color color, String screen) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(new Color(240,240,240));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                new EmptyBorder(20, 10, 20, 10)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel ico = new JLabel(icon, SwingConstants.CENTER);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 34));

        JLabel lbl = new JLabel(label, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        lbl.setForeground(color);

        card.add(ico, BorderLayout.CENTER);
        card.add(lbl, BorderLayout.SOUTH);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { frame.showScreen(screen); }
            public void mouseEntered(java.awt.event.MouseEvent e) { card.setBackground(new Color(220,220,220)); }
            public void mouseExited(java.awt.event.MouseEvent e)  { card.setBackground(new Color(240,240,240)); }
        });
        return card;
    }

    private JPanel makeBottomBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 12));
        JButton logout = UIHelper.makeButton("Logout", UIHelper.ACCENT_RED);
        logout.addActionListener(e -> {
            if (UIHelper.confirm(this, "Are you sure you want to logout?")) frame.logout();
        });
        bar.add(logout);
        return bar;
    }

    @Override
    public void refresh() {
        ATMSession s = ATMSession.getInstance();
        welcomeLabel.setText("Welcome, " + s.getFullName());
        cardLabel.setText("Card: " + s.getCardNumber());
        typeLabel.setText("Account: " + s.getAccountType());
    }
}
