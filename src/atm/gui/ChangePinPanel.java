package atm.gui;

import atm.controller.ATMController;

import javax.swing.*;
import java.awt.*;

/**
 * Change PIN screen — verifies old PIN, enforces format rules.
 */
public class ChangePinPanel extends JPanel implements Refreshable {

    private final MainFrame frame;
    private JPasswordField oldPinField;
    private JPasswordField newPinField;
    private JPasswordField confirmPinField;

    public ChangePinPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel card = UIHelper.makeCard();
        card.setPreferredSize(new Dimension(440, 420));
        card.setLayout(new BorderLayout(0, 16));

        card.add(UIHelper.makeTitle("🔐 Change PIN"), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        body.add(makeRow("Current PIN:", oldPinField     = UIHelper.makePasswordField()));
        body.add(Box.createVerticalStrut(14));
        body.add(makeRow("New PIN (4-6 digits):", newPinField     = UIHelper.makePasswordField()));
        body.add(Box.createVerticalStrut(14));
        body.add(makeRow("Confirm New PIN:", confirmPinField = UIHelper.makePasswordField()));
        body.add(Box.createVerticalStrut(8));

        JLabel rules = UIHelper.makeMuted("PIN must be 4 to 6 numeric digits.");
        rules.setAlignmentX(LEFT_ALIGNMENT);
        body.add(rules);
        body.add(Box.createVerticalStrut(22));

        JButton changeBtn = UIHelper.makeButton("CHANGE PIN", new Color(180, 50, 100));
        changeBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        changeBtn.setAlignmentX(CENTER_ALIGNMENT);
        changeBtn.addActionListener(e -> doChangePin());
        body.add(changeBtn);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton back = UIHelper.makeButton("← Back", new Color(220,220,220));
        back.addActionListener(e -> { clearFields(); frame.showScreen(MainFrame.CUSTOMER_MENU); });
        footer.add(back);

        card.add(body,   BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        add(card);
    }

    private JPanel makeRow(String label, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(0, 6));
        row.add(UIHelper.makeLabel(label), BorderLayout.NORTH);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private void doChangePin() {
        String oldPin  = new String(oldPinField.getPassword()).trim();
        String newPin  = new String(newPinField.getPassword()).trim();
        String confirm = new String(confirmPinField.getPassword()).trim();

        if (oldPin.isEmpty() || newPin.isEmpty() || confirm.isEmpty()) {
            UIHelper.showError(this, "Please fill all fields."); return;
        }
        try {
            ATMController ctrl = new ATMController();
            ctrl.changePin(oldPin, newPin, confirm);
            clearFields();
            UIHelper.showSuccess(this, "PIN changed successfully. Please login again.");
            frame.logout();
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }

    private void clearFields() {
        oldPinField.setText(""); newPinField.setText(""); confirmPinField.setText("");
    }

    @Override
    public void refresh() { clearFields(); }
}
