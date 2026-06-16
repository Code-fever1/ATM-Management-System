package atm.gui;

import atm.controller.ATMController;
import atm.controller.ATMSession;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Login screen — card number + PIN, with Customer/Admin tabs.
 */
public class LoginPanel extends JPanel {

    private final MainFrame frame;
    private JTextField cardField;
    private JPasswordField pinField;
    private JLabel statusLabel;

    public LoginPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel card = UIHelper.makeCard();
        card.setLayout(new BorderLayout(0, 20));
        card.setPreferredSize(new Dimension(420, 480));

        JPanel header = new JPanel(new BorderLayout(0, 6));
        JLabel atm = new JLabel("🏦 ATM", SwingConstants.CENTER);
        atm.setFont(new Font("SansSerif", Font.BOLD, 40));
        atm.setForeground(UIHelper.ACCENT_GOLD);
        JLabel title = UIHelper.makeTitle("ATM Management System");
        JLabel sub = UIHelper.makeMuted("Secure Banking at Your Fingertips");
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        header.add(atm, BorderLayout.NORTH);
        header.add(title, BorderLayout.CENTER);
        header.add(sub, BorderLayout.SOUTH);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        form.add(makeFormRow("Card Number / ID", cardField = UIHelper.makeField()));
        form.add(Box.createVerticalStrut(14));
        form.add(makeFormRow("PIN", pinField = UIHelper.makePasswordField()));
        form.add(Box.createVerticalStrut(20));

        JButton loginBtn = UIHelper.makeButton("  LOGIN  ", UIHelper.ACCENT_BLUE);
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.addActionListener(this::onLogin);
        form.add(loginBtn);

        form.add(Box.createVerticalStrut(12));
        statusLabel = UIHelper.makeMuted("");
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        form.add(statusLabel);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JLabel hint = UIHelper.makeMuted("Demo — Customer: 1234567890 / 1234  |  Admin: ADMIN / admin123");
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        footer.add(hint);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        add(card);

        cardField.addActionListener(e -> pinField.requestFocus());
        pinField.addActionListener(this::onLogin);
    }

    private JPanel makeFormRow(String labelText, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(0, 6));
        JLabel lbl = UIHelper.makeLabel(labelText);
        row.add(lbl, BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private void onLogin(ActionEvent e) {
        String card = cardField.getText().trim();
        String pin  = new String(pinField.getPassword()).trim();

        if (card.isEmpty() || pin.isEmpty()) {
            setStatus("Please enter card number and PIN.", UIHelper.ACCENT_RED);
            return;
        }

        try {
            ATMController ctrl = new ATMController();
            boolean ok = ctrl.authenticate(card, pin);
            if (ok) {
                cardField.setText("");
                pinField.setText("");
                setStatus("", Color.DARK_GRAY);
                if (ATMSession.getInstance().isAdmin()) {
                    frame.showScreen(MainFrame.ADMIN);
                } else {
                    frame.showScreen(MainFrame.CUSTOMER_MENU);
                }
            } else {
                setStatus("Invalid card number or PIN.", UIHelper.ACCENT_RED);
                pinField.setText("");
            }
        } catch (Exception ex) {
            setStatus("Error: " + ex.getMessage(), UIHelper.ACCENT_RED);
        }
    }

    private void setStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }
}
