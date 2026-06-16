package atm.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Shared UI constants and factory helpers.
 * Uses default Swing/system look-and-feel colors.
 */
public class UIHelper {

    public static final Color ACCENT_BLUE  = new Color(66, 135, 245);
    public static final Color ACCENT_GREEN = new Color(52, 199, 89);
    public static final Color ACCENT_RED   = new Color(255, 69, 58);
    public static final Color ACCENT_GOLD  = new Color(200, 160, 0);

    public static final Font FONT_TITLE   = new Font("SansSerif", Font.BOLD, 26);
    public static final Font FONT_HEADING = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_BODY    = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_SMALL   = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_MONO    = new Font("Monospaced", Font.PLAIN, 13);

    public static JLabel makeTitle(String text) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(FONT_TITLE);
        return lbl;
    }

    public static JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_BODY);
        return lbl;
    }

    public static JLabel makeMuted(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SMALL);
        return lbl;
    }

    public static JTextField makeField() {
        JTextField f = new JTextField();
        styleField(f);
        return f;
    }

    public static JPasswordField makePasswordField() {
        JPasswordField f = new JPasswordField();
        styleField(f);
        return f;
    }

    private static void styleField(JTextField f) {
        f.setFont(FONT_BODY);
        f.setPreferredSize(new Dimension(0, 32));
    }

    public static JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }

    public static JPanel makeCard() {
        JPanel p = new JPanel();
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(),
                new EmptyBorder(20, 25, 20, 25)
        ));
        return p;
    }

    public static void showError(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showSuccess(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
