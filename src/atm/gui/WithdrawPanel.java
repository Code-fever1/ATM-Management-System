package atm.gui;

import atm.controller.ATMController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Withdrawal screen with quick-amount buttons and custom amount field.
 */
public class WithdrawPanel extends JPanel implements Refreshable {

    private final MainFrame frame;
    private JTextField amountField;
    private JLabel balanceLabel;

    public WithdrawPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel card = UIHelper.makeCard();
        card.setPreferredSize(new Dimension(500, 500));
        card.setLayout(new BorderLayout(0, 16));

        JPanel header = makeHeader();
        JPanel body   = makeBody();
        JPanel footer = makeFooter();

        card.add(header, BorderLayout.NORTH);
        card.add(body,   BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        add(card);
    }

    private JPanel makeHeader() {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        JLabel title = UIHelper.makeTitle("💰 Cash Withdrawal");
        balanceLabel = UIHelper.makeMuted("Available Balance: PKR —");
        balanceLabel.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(title, BorderLayout.NORTH);
        p.add(balanceLabel, BorderLayout.SOUTH);
        return p;
    }

    private JPanel makeBody() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel quickLbl = UIHelper.makeLabel("Quick Amounts:");
        quickLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(quickLbl);
        p.add(Box.createVerticalStrut(10));

        int[] amounts = {500, 1000, 2000, 5000, 10000, 20000};
        JPanel grid = new JPanel(new GridLayout(2, 3, 10, 10));
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        for (int amt : amounts) {
            JButton btn = UIHelper.makeButton("PKR " + amt, new Color(220,220,220));
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UIHelper.ACCENT_BLUE, 1),
                    new EmptyBorder(6, 4, 6, 4)
            ));
            btn.addActionListener(e -> amountField.setText(String.valueOf(amt)));
            grid.add(btn);
        }
        p.add(grid);
        p.add(Box.createVerticalStrut(18));

        JLabel customLbl = UIHelper.makeLabel("Or enter custom amount (multiples of 500):");
        customLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(customLbl);
        p.add(Box.createVerticalStrut(6));

        amountField = UIHelper.makeField();
        amountField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        p.add(amountField);
        p.add(Box.createVerticalStrut(20));

        JButton withdrawBtn = UIHelper.makeButton("WITHDRAW", UIHelper.ACCENT_BLUE);
        withdrawBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        withdrawBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        withdrawBtn.addActionListener(e -> doWithdraw());
        p.add(withdrawBtn);

        return p;
    }

    private JPanel makeFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton back = UIHelper.makeButton("← Back", new Color(220,220,220));
        back.addActionListener(e -> { amountField.setText(""); frame.showScreen(MainFrame.CUSTOMER_MENU); });
        p.add(back);
        return p;
    }

    private void doWithdraw() {
        String txt = amountField.getText().trim();
        if (txt.isEmpty()) { UIHelper.showError(this, "Please enter an amount."); return; }
        double amount;
        try { amount = Double.parseDouble(txt); } catch (NumberFormatException ex) {
            UIHelper.showError(this, "Invalid amount. Enter a numeric value."); return;
        }
        try {
            ATMController ctrl = new ATMController();
            ctrl.withdraw(amount);
            amountField.setText("");
            UIHelper.showSuccess(this, "PKR " + String.format("%.2f", amount) + " withdrawn successfully.");
            refresh();
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        try {
            ATMController ctrl = new ATMController();
            double bal = ctrl.checkBalance();
            balanceLabel.setText(String.format("Available Balance: PKR %.2f", bal));
        } catch (Exception e) {
            balanceLabel.setText("Balance: unavailable");
        }
    }
}
