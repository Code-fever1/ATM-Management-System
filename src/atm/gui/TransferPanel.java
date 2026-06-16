package atm.gui;

import atm.controller.ATMController;

import javax.swing.*;
import java.awt.*;

/**
 * Fund Transfer screen.
 */
public class TransferPanel extends JPanel implements Refreshable {

    private final MainFrame frame;
    private JTextField targetField;
    private JTextField amountField;
    private JLabel balanceLabel;

    public TransferPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel card = UIHelper.makeCard();
        card.setPreferredSize(new Dimension(480, 420));
        card.setLayout(new BorderLayout(0, 16));

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.add(UIHelper.makeTitle("💸 Fund Transfer"), BorderLayout.NORTH);
        balanceLabel = UIHelper.makeMuted("Available Balance: PKR —");
        balanceLabel.setHorizontalAlignment(SwingConstants.CENTER);
        header.add(balanceLabel, BorderLayout.SOUTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel targetLbl = UIHelper.makeLabel("Recipient Card Number:");
        targetLbl.setAlignmentX(LEFT_ALIGNMENT);
        body.add(targetLbl);
        body.add(Box.createVerticalStrut(6));
        targetField = UIHelper.makeField();
        targetField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        body.add(targetField);
        body.add(Box.createVerticalStrut(14));

        JLabel amtLbl = UIHelper.makeLabel("Transfer Amount (PKR):");
        amtLbl.setAlignmentX(LEFT_ALIGNMENT);
        body.add(amtLbl);
        body.add(Box.createVerticalStrut(6));
        amountField = UIHelper.makeField();
        amountField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        body.add(amountField);
        body.add(Box.createVerticalStrut(6));

        JLabel note = UIHelper.makeMuted("Enter the 10-digit card number of the recipient.");
        note.setAlignmentX(LEFT_ALIGNMENT);
        body.add(note);
        body.add(Box.createVerticalStrut(20));

        JButton transferBtn = UIHelper.makeButton("TRANSFER", new Color(120, 60, 220));
        transferBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        transferBtn.setAlignmentX(CENTER_ALIGNMENT);
        transferBtn.addActionListener(e -> doTransfer());
        body.add(transferBtn);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton back = UIHelper.makeButton("← Back", new Color(220,220,220));
        back.addActionListener(e -> { clearFields(); frame.showScreen(MainFrame.CUSTOMER_MENU); });
        footer.add(back);

        card.add(header, BorderLayout.NORTH);
        card.add(body,   BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        add(card);
    }

    private void doTransfer() {
        String target = targetField.getText().trim();
        String amtStr = amountField.getText().trim();

        if (target.isEmpty() || amtStr.isEmpty()) {
            UIHelper.showError(this, "Please fill all fields."); return;
        }
        if (!target.matches("\\d{10}")) {
            UIHelper.showError(this, "Card number must be 10 digits."); return;
        }
        double amount;
        try { amount = Double.parseDouble(amtStr); } catch (NumberFormatException ex) {
            UIHelper.showError(this, "Invalid amount."); return;
        }
        if (!UIHelper.confirm(this, "Transfer PKR " + String.format("%.2f", amount) + " to " + target + "?")) return;
        try {
            ATMController ctrl = new ATMController();
            ctrl.transfer(target, amount);
            clearFields();
            UIHelper.showSuccess(this, "Transfer successful.");
            refresh();
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }

    private void clearFields() { targetField.setText(""); amountField.setText(""); }

    @Override
    public void refresh() {
        try {
            ATMController ctrl = new ATMController();
            balanceLabel.setText(String.format("Available Balance: PKR %.2f", ctrl.checkBalance()));
        } catch (Exception e) { balanceLabel.setText("Balance: unavailable"); }
    }
}
