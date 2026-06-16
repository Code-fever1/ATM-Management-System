package atm.gui;

import atm.controller.AdminController;
import atm.model.Transaction;
import atm.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Admin Panel — tabbed interface for:
 *  Tab 1: Manage Accounts (CRUD + Search)
 *  Tab 2: All Transactions (view + filter)
 */
public class AdminPanel extends JPanel implements Refreshable {

    private final MainFrame frame;

    private DefaultTableModel accountModel;
    private DefaultTableModel txnModel;
    private JTextField searchAccountField;
    private JTextField searchTxnField;

    private JTextField  editCard;
    private JTextField  editName;
    private JTextField  editCnic;
    private JTextField  editPhone;
    private JTextField  editEmail;
    private JComboBox<String> editType;
    private JTextField  editBalance;
    private JPasswordField editPin;

    public AdminPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        add(makeTopBar(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(new Color(200,200,200));
        tabs.setForeground(Color.BLACK);
        tabs.setFont(UIHelper.FONT_HEADING);
        tabs.addTab("  👤 Manage Accounts  ", makeAccountsTab());
        tabs.addTab("  📑 All Transactions  ", makeTransactionsTab());

        add(tabs, BorderLayout.CENTER);
        add(makeBottomBar(), BorderLayout.SOUTH);
    }

    private JPanel makeTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(new EmptyBorder(14, 24, 14, 24));
        JLabel title = new JLabel("🏦 ATM Admin Panel");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(UIHelper.ACCENT_GOLD);
        bar.add(title, BorderLayout.WEST);
        JLabel sub = UIHelper.makeMuted("System Administrator — Full Access");
        sub.setHorizontalAlignment(SwingConstants.RIGHT);
        bar.add(sub, BorderLayout.EAST);
        return bar;
    }

    private JPanel makeBottomBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 10));
        JButton logout = UIHelper.makeButton("Logout", UIHelper.ACCENT_RED);
        logout.addActionListener(e -> {
            if (UIHelper.confirm(this, "Logout from Admin Panel?")) frame.logout();
        });
        bar.add(logout);
        return bar;
    }

    // ─────────────────── ACCOUNTS TAB ───────────────────

    private JSplitPane makeAccountsTab() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, makeAccountTable(), makeAccountForm());
        split.setBackground(new Color(200,200,200));
        split.setDividerLocation(580);
        split.setDividerSize(4);
        split.setBorder(null);
        return split;
    }

    private JPanel makeAccountTable() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBorder(new EmptyBorder(12, 12, 0, 6));

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchAccountField = UIHelper.makeField();
        searchAccountField.setToolTipText("Search by name, card number, or phone...");
        JButton searchBtn = UIHelper.makeButton("Search", UIHelper.ACCENT_BLUE);
        searchBtn.addActionListener(e -> searchAccounts());
        JButton clearBtn = UIHelper.makeButton("All", new Color(220,220,220));
        clearBtn.addActionListener(e -> { searchAccountField.setText(""); loadAccounts(); });
        searchBar.add(searchAccountField, BorderLayout.CENTER);
        JPanel btns = new JPanel(new GridLayout(1, 2, 4, 0));
        btns.add(searchBtn); btns.add(clearBtn);
        searchBar.add(btns, BorderLayout.EAST);

        String[] cols = {"Card Number", "Full Name", "Type", "Balance (PKR)", "CNIC", "Phone"};
        accountModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = buildStyledTable(accountModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(110);
        table.getColumnModel().getColumn(1).setPreferredWidth(130);
        table.getColumnModel().getColumn(2).setPreferredWidth(75);
        table.getColumnModel().getColumn(3).setPreferredWidth(105);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateForm(table);
        });

        JScrollPane scroll = styledScroll(table);
        p.add(searchBar, BorderLayout.NORTH);
        p.add(scroll,    BorderLayout.CENTER);
        return p;
    }

    private JPanel makeAccountForm() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBorder(new EmptyBorder(12, 6, 12, 12));

        JLabel formTitle = UIHelper.makeLabel("Account Details");
        formTitle.setFont(UIHelper.FONT_HEADING);
        formTitle.setBorder(new EmptyBorder(0, 0, 6, 0));

        JPanel fields = new JPanel(new GridLayout(8, 2, 8, 10));

        editCard    = UIHelper.makeField();
        editName    = UIHelper.makeField();
        editCnic    = UIHelper.makeField();
        editPhone   = UIHelper.makeField();
        editEmail   = UIHelper.makeField();
        editType    = new JComboBox<>(new String[]{"SAVINGS", "CURRENT"});
        editType.setBackground(new Color(40, 50, 85));
        editType.setForeground(Color.BLACK);
        editType.setFont(UIHelper.FONT_BODY);
        editBalance = UIHelper.makeField();
        editPin     = UIHelper.makePasswordField();

        fields.add(UIHelper.makeLabel("Card Number:")); fields.add(editCard);
        fields.add(UIHelper.makeLabel("Full Name:"));   fields.add(editName);
        fields.add(UIHelper.makeLabel("CNIC:"));        fields.add(editCnic);
        fields.add(UIHelper.makeLabel("Phone:"));       fields.add(editPhone);
        fields.add(UIHelper.makeLabel("Email:"));       fields.add(editEmail);
        fields.add(UIHelper.makeLabel("Account Type:")); fields.add(editType);
        fields.add(UIHelper.makeLabel("Balance (PKR):")); fields.add(editBalance);
        fields.add(UIHelper.makeLabel("PIN (new/add):")); fields.add(editPin);

        JPanel actions = new JPanel(new GridLayout(2, 2, 8, 8));

        JButton addBtn    = UIHelper.makeButton("➕ Add",    UIHelper.ACCENT_GREEN);
        JButton updateBtn = UIHelper.makeButton("✏️ Update", UIHelper.ACCENT_BLUE);
        JButton deleteBtn = UIHelper.makeButton("🗑 Delete", UIHelper.ACCENT_RED);
        JButton clearBtn  = UIHelper.makeButton("✕ Clear",  new Color(220,220,220));

        addBtn.addActionListener(e    -> addAccount());
        updateBtn.addActionListener(e -> updateAccount());
        deleteBtn.addActionListener(e -> deleteAccount());
        clearBtn.addActionListener(e  -> clearForm());

        actions.add(addBtn); actions.add(updateBtn);
        actions.add(deleteBtn); actions.add(clearBtn);

        p.add(formTitle, BorderLayout.NORTH);
        p.add(fields,    BorderLayout.CENTER);
        p.add(actions,   BorderLayout.SOUTH);
        return p;
    }

    private void populateForm(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) return;
        String card = (String) accountModel.getValueAt(row, 0);
        try {
            AdminController ctrl = new AdminController();
            User u = ctrl.getAccountByCard(card);
            if (u == null) return;
            editCard.setText(u.getCardNumber());
            editName.setText(u.getFullName());
            editCnic.setText(u.getCnic());
            editPhone.setText(u.getPhone());
            editEmail.setText(u.getEmail());
            editType.setSelectedItem(u.getAccountType());
            editBalance.setText(String.valueOf(u.getBalance()));
            editPin.setText("");
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }

    private void addAccount() {
        String pin = new String(editPin.getPassword()).trim();
        try {
            User u = buildUserFromForm();
            AdminController ctrl = new AdminController();
            ctrl.addAccount(u, pin);
            UIHelper.showSuccess(this, "Account added successfully.");
            clearForm();
            loadAccounts();
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }

    private void updateAccount() {
        try {
            User u = buildUserFromForm();
            AdminController ctrl = new AdminController();
            if (ctrl.updateAccount(u)) {
                UIHelper.showSuccess(this, "Account updated.");
                loadAccounts();
            }
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }

    private void deleteAccount() {
        String card = editCard.getText().trim();
        if (card.isEmpty()) { UIHelper.showError(this, "Select an account first."); return; }
        if (!UIHelper.confirm(this, "Deactivate account " + card + "?")) return;
        try {
            AdminController ctrl = new AdminController();
            ctrl.deleteAccount(card);
            UIHelper.showSuccess(this, "Account deactivated.");
            clearForm();
            loadAccounts();
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }

    private User buildUserFromForm() {
        String card    = editCard.getText().trim();
        String name    = editName.getText().trim();
        String cnic    = editCnic.getText().trim();
        String phone   = editPhone.getText().trim();
        String email   = editEmail.getText().trim();
        String type    = (String) editType.getSelectedItem();
        double balance = 0;
        String balStr  = editBalance.getText().trim();
        if (!balStr.isEmpty()) {
            try { balance = Double.parseDouble(balStr); }
            catch (NumberFormatException ex) { throw new IllegalArgumentException("Balance must be numeric."); }
        }
        if (name.isEmpty()) throw new IllegalArgumentException("Full name is required.");
        return new User(name, cnic, phone, email, card, type, balance);
    }

    private void clearForm() {
        editCard.setText(""); editName.setText(""); editCnic.setText("");
        editPhone.setText(""); editEmail.setText(""); editBalance.setText(""); editPin.setText("");
        editType.setSelectedIndex(0);
    }

    private void searchAccounts() {
        String q = searchAccountField.getText().trim();
        try {
            AdminController ctrl = new AdminController();
            List<User> users = ctrl.searchAccounts(q);
            populateAccountTable(users);
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }

    private void loadAccounts() {
        try {
            AdminController ctrl = new AdminController();
            populateAccountTable(ctrl.getAllAccounts());
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }

    private void populateAccountTable(List<User> users) {
        accountModel.setRowCount(0);
        for (User u : users) {
            accountModel.addRow(new Object[]{
                    u.getCardNumber(), u.getFullName(), u.getAccountType(),
                    String.format("%.2f", u.getBalance()), u.getCnic(), u.getPhone()
            });
        }
    }

    // ─────────────────── TRANSACTIONS TAB ───────────────────

    private JPanel makeTransactionsTab() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchTxnField = UIHelper.makeField();
        searchTxnField.setToolTipText("Filter by card number...");
        JButton filterBtn = UIHelper.makeButton("Filter", UIHelper.ACCENT_BLUE);
        filterBtn.addActionListener(e -> filterTransactions());
        JButton allBtn = UIHelper.makeButton("Show All", new Color(220,220,220));
        allBtn.addActionListener(e -> { searchTxnField.setText(""); loadTransactions(); });
        searchBar.add(searchTxnField, BorderLayout.CENTER);
        JPanel btns2 = new JPanel(new GridLayout(1, 2, 4, 0));
        btns2.add(filterBtn); btns2.add(allBtn);
        searchBar.add(btns2, BorderLayout.EAST);

        String[] cols = {"#", "Card Number", "Type", "Amount (PKR)", "Description", "Timestamp"};
        txnModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = buildStyledTable(txnModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(220);
        table.getColumnModel().getColumn(5).setPreferredWidth(150);

        JScrollPane scroll = styledScroll(table);
        p.add(searchBar, BorderLayout.NORTH);
        p.add(scroll,    BorderLayout.CENTER);
        return p;
    }

    private void loadTransactions() {
        try {
            AdminController ctrl = new AdminController();
            populateTxnTable(ctrl.getAllTransactions());
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }

    private void filterTransactions() {
        try {
            AdminController ctrl = new AdminController();
            populateTxnTable(ctrl.searchTransactions(searchTxnField.getText().trim()));
        } catch (Exception ex) {
            UIHelper.showError(this, ex.getMessage());
        }
    }

    private void populateTxnTable(List<Transaction> txns) {
        txnModel.setRowCount(0);
        int i = 1;
        for (Transaction t : txns) {
            txnModel.addRow(new Object[]{
                    i++, t.getCardNumber(), t.getType(),
                    String.format("%.2f", t.getAmount()), t.getDescription(), t.getTimestamp()
            });
        }
    }

    // ─────────────────── HELPERS ───────────────────

    private JTable buildStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(UIHelper.FONT_MONO);
        table.setRowHeight(28);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBackground(sel ? new Color(220,220,220) : (r % 2 == 0 ? new Color(240,240,240) : new Color(28, 38, 68)));
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
        return table;
    }

    private JScrollPane styledScroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        return scroll;
    }

    @Override
    public void refresh() {
        loadAccounts();
        loadTransactions();
    }
}
