package atm.gui;

import atm.controller.ATMController;

import javax.swing.*;
import java.awt.*;

/**
 * Deposit screen.
 */
public class DepositPanel extends JPanel implements Refreshable {

    private final MainFrame frame;
    private JTextField amountField;
    private JLabel balanceLabel;

    public DepositPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel card = UIHelper.makeCard();
        card.setPreferredSize(new Dimension(460, 360));
        card.setLayout(new BorderLayout(0, 16));

        JPanel header = new JPanel(new BorderLayout(0, 4));
        JLabel title = UIHelper.makeTitle("📥 Cash Deposit");
        balanceLabel = UIHelper.makeMuted("Current Balance: PKR —");
        balanceLabel.setHorizontalAlignment(SwingConstants.CENTER);
        header.add(title, BorderLayout.NORTH);
        header.add(balanceLabel, BorderLayout.SOUTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel amtLbl = UIHelper.makeLabel("Deposit Amount (PKR):");
        amtLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(amtLbl);
        body.add(Box.createVerticalStrut(8));

        amountField = UIHelper.makeField();
        amountField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        body.add(amountField);
        body.add(Box.createVerticalStrut(8));

        JLabel note = UIHelper.makeMuted("Maximum deposit: PKR 1,000,000 per transaction.");
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(note);
        body.add(Box.createVerticalStrut(20));

        JButton depositBtn = UIHelper.makeButton("DEPOSIT", UIHelper.ACCENT_GREEN);
        depositBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        depositBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        depositBtn.addActionListener(e -> doDeposit());
        body.add(depositBtn);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton back = UIHelper.makeButton("← Back", new Color(220,220,220));
        back.addActionListener(e -> { amountField.setText(""); frame.showScreen(MainFrame.CUSTOMER_MENU); });
        footer.add(back);

        card.add(header, BorderLayout.NORTH);
        card.add(body,   BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        add(card);
    }

    private void doDeposit() {
        String txt = amountField.getText().trim();
        if (txt.isEmpty()) { UIHelper.showError(this, "Please enter an amount."); return; }
        double amount;
        try { amount = Double.parseDouble(txt); } catch (NumberFormatException ex) {
            UIHelper.showError(this, "Invalid amount."); return;
        }
        try {
            ATMController ctrl = new ATMController();
            ctrl.deposit(amount);
            amountField.setText("");
            UIHelper.showSuccess(this, "PKR " + String.format("%.2f", amount) + " deposited successfully.");
            refresh();
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        try {
            ATMController ctrl = new ATMController();
            balanceLabel.setText(String.format("Current Balance: PKR %.2f", ctrl.checkBalance()));
        } catch (Exception e) { balanceLabel.setText("Balance: unavailable"); }
    }
}
