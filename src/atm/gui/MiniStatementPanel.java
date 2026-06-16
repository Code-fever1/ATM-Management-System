package atm.gui;

import atm.controller.ATMController;
import atm.model.Transaction;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Mini Statement — last 10 transactions in a styled table.
 */
public class MiniStatementPanel extends JPanel implements Refreshable {

    private final MainFrame frame;
    private DefaultTableModel tableModel;

    private static final Color COL_WITHDRAWAL   = new Color(255, 100, 100);
    private static final Color COL_DEPOSIT      = new Color(100, 220, 120);
    private static final Color COL_TRANSFER_OUT = new Color(255, 180, 60);
    private static final Color COL_TRANSFER_IN  = new Color(100, 180, 255);
    private static final Color COL_OTHER        = Color.DARK_GRAY;

    public MiniStatementPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(16, 24, 16, 24));
        header.add(UIHelper.makeTitle("📋 Mini Statement (Last 10 Transactions)"), BorderLayout.CENTER);

        String[] cols = {"#", "Date & Time", "Type", "Description", "Amount (PKR)"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(tableModel);
        table.setFont(UIHelper.FONT_MONO);
        table.setRowHeight(30);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(220);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBackground(sel ? new Color(220,220,220) : new Color(240,240,240));
                String type = (String) t.getValueAt(r, 2);
                Color fg = switch (type == null ? "" : type) {
                    case "WITHDRAWAL"   -> COL_WITHDRAWAL;
                    case "DEPOSIT"      -> COL_DEPOSIT;
                    case "TRANSFER_OUT" -> COL_TRANSFER_OUT;
                    case "TRANSFER_IN"  -> COL_TRANSFER_IN;
                    default             -> COL_OTHER;
                };
                setForeground(sel ? Color.BLACK : fg);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 12));
        JButton back = UIHelper.makeButton("← Back", new Color(220,220,220));
        back.addActionListener(e -> frame.showScreen(MainFrame.CUSTOMER_MENU));
        footer.add(back);
        JButton refreshBtn = UIHelper.makeButton("⟳ Refresh", UIHelper.ACCENT_BLUE);
        refreshBtn.addActionListener(e -> refresh());
        footer.add(refreshBtn);

        add(header, BorderLayout.NORTH);
        add(scroll,  BorderLayout.CENTER);
        add(footer,  BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        tableModel.setRowCount(0);
        try {
            ATMController ctrl = new ATMController();
            List<Transaction> txns = ctrl.getTransactionHistory();
            int i = 1;
            for (Transaction t : txns) {
                tableModel.addRow(new Object[]{
                        i++,
                        t.getTimestamp(),
                        t.getType(),
                        t.getDescription(),
                        String.format("%.2f", t.getAmount())
                });
            }
            if (txns.isEmpty()) {
                tableModel.addRow(new Object[]{"—", "—", "—", "No transactions found", "—"});
            }
        } catch (Exception e) {
            tableModel.addRow(new Object[]{"ERR", "", "", e.getMessage(), ""});
        }
    }
}
