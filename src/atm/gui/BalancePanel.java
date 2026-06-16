package atm.gui;

import atm.controller.ATMController;
import atm.controller.ATMSession;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Balance inquiry screen.
 */
public class BalancePanel extends JPanel implements Refreshable {

    private final MainFrame frame;
    private JLabel balanceValue;
    private JLabel accountType;
    private JLabel cardNumber;
    private JLabel timestamp;
    private JLabel interestLabel;

    public BalancePanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel card = UIHelper.makeCard();
        card.setPreferredSize(new Dimension(460, 420));
        card.setLayout(new BorderLayout(0, 16));

        card.add(UIHelper.makeTitle("📊 Account Balance"), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(6, 1, 0, 14));

        balanceValue = new JLabel("PKR —", SwingConstants.CENTER);
        balanceValue.setFont(new Font("SansSerif", Font.BOLD, 36));        balanceValue.setForeground(new Color(0, 150, 0));

        accountType  = makeInfoRow("Account Type", "—");
        cardNumber   = makeInfoRow("Card Number",  "—");
        timestamp    = makeInfoRow("As of",         "—");
        interestLabel= makeInfoRow("Annual Interest","—");

        body.add(balanceValue);
        body.add(accountType);
        body.add(cardNumber);
        body.add(interestLabel);
        body.add(timestamp);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton back = UIHelper.makeButton("← Back", new Color(220,220,220));
        back.addActionListener(e -> frame.showScreen(MainFrame.CUSTOMER_MENU));
        footer.add(back);

        card.add(body,   BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        add(card);
    }

    private JLabel makeInfoRow(String labelText, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBorder(new EmptyBorder(8, 14, 8, 14));
        JLabel lbl = UIHelper.makeMuted(labelText + ": ");
        JLabel val = UIHelper.makeLabel(value);
        val.setHorizontalAlignment(SwingConstants.RIGHT);
        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.EAST);
        return val;
    }

    @Override
    public void refresh() {
        try {
            ATMController ctrl = new ATMController();
            ATMSession s = ATMSession.getInstance();
            double bal  = ctrl.checkBalance();
            double rate = "SAVINGS".equals(s.getAccountType()) ? 0.05 : 0.02;

            balanceValue.setText(String.format("PKR %.2f", bal));
            accountType.setText(s.getAccountType());
            cardNumber.setText(s.getCardNumber());
            interestLabel.setText(String.format("PKR %.2f (%.0f%% p.a.)", bal * rate, rate * 100));
            timestamp.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy  HH:mm:ss")));
        } catch (Exception e) {
            balanceValue.setText("Error");
        }
    }
}
