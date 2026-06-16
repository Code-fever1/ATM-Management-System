package atm.gui;

import atm.controller.ATMSession;

import javax.swing.*;
import java.awt.*;

/**
 * Main application window using CardLayout for screen navigation.
 */
public class MainFrame extends JFrame {

    private final CardLayout cardLayout;
    private final JPanel container;

    public static final String LOGIN         = "LOGIN";
    public static final String CUSTOMER_MENU = "CUSTOMER_MENU";
    public static final String WITHDRAW      = "WITHDRAW";
    public static final String DEPOSIT       = "DEPOSIT";
    public static final String TRANSFER      = "TRANSFER";
    public static final String BALANCE       = "BALANCE";
    public static final String MINI_STMT     = "MINI_STMT";
    public static final String CHANGE_PIN    = "CHANGE_PIN";
    public static final String ADMIN         = "ADMIN";

    private static MainFrame instance;

    private MainFrame() {
        setTitle("ATM Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        container  = new JPanel(cardLayout);

        container.add(new LoginPanel(this),         LOGIN);
        container.add(new CustomerMenuPanel(this),  CUSTOMER_MENU);
        container.add(new WithdrawPanel(this),      WITHDRAW);
        container.add(new DepositPanel(this),       DEPOSIT);
        container.add(new TransferPanel(this),      TRANSFER);
        container.add(new BalancePanel(this),       BALANCE);
        container.add(new MiniStatementPanel(this), MINI_STMT);
        container.add(new ChangePinPanel(this),     CHANGE_PIN);
        container.add(new AdminPanel(this),         ADMIN);

        add(container);
        showScreen(LOGIN);
    }

    public static MainFrame getInstance() {
        if (instance == null) instance = new MainFrame();
        return instance;
    }

    public void showScreen(String name) {
        if (CUSTOMER_MENU.equals(name) || WITHDRAW.equals(name) || DEPOSIT.equals(name)
                || TRANSFER.equals(name) || BALANCE.equals(name)
                || MINI_STMT.equals(name) || CHANGE_PIN.equals(name)) {
            refreshPanel(name);
        }
        if (ADMIN.equals(name)) refreshPanel(name);
        cardLayout.show(container, name);
    }

    private void refreshPanel(String name) {
        for (Component c : container.getComponents()) {
            if (c instanceof Refreshable r) {
                String constraint = (String) ((JPanel) container).getClientProperty(c);
                if (name.equals(constraint)) { r.refresh(); break; }
            }
        }
        for (Component c : container.getComponents()) {
            if (name.equals(getConstraintFor(c))) {
                if (c instanceof Refreshable r) r.refresh();
                break;
            }
        }
    }

    private String getConstraintFor(Component c) {
        if (c instanceof LoginPanel)         return LOGIN;
        if (c instanceof CustomerMenuPanel)  return CUSTOMER_MENU;
        if (c instanceof WithdrawPanel)      return WITHDRAW;
        if (c instanceof DepositPanel)       return DEPOSIT;
        if (c instanceof TransferPanel)      return TRANSFER;
        if (c instanceof BalancePanel)       return BALANCE;
        if (c instanceof MiniStatementPanel) return MINI_STMT;
        if (c instanceof ChangePinPanel)     return CHANGE_PIN;
        if (c instanceof AdminPanel)         return ADMIN;
        return "";
    }

    public void logout() {
        ATMSession.getInstance().endSession();
        showScreen(LOGIN);
    }
}
