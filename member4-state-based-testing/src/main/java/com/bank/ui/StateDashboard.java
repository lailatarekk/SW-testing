package com.bank.ui;

import com.bank.controller.AccountController;
import com.bank.model.Account;
import com.bank.model.AccountEvent;
import com.bank.model.AccountState;
import com.bank.model.AccountStateMachine;
import com.bank.model.Action;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.EnumMap;
import java.util.Map;

/**
 * Client dashboard with an admin panel and a live state diagram.
 * Shows how the account state controls which buttons are enabled.
 *
 * Run normally:            java com.bank.ui.StateDashboard
 * Capture demo screenshots: java com.bank.ui.StateDashboard --screenshots docs/screenshots
 */
public class StateDashboard extends JFrame {

    private static final Color OK = new Color(0x1E7B34);
    private static final Color ERR = new Color(0xB3261E);

    private final Account account = new Account("123456789", "John Doe", 1000.0);
    private final Account janeVerified = new Account("987654321", "Jane Roe", 500.0, AccountState.VERIFIED);
    private final Account oldClosed = new Account("555000111", "Old Client", 50.0, AccountState.CLOSED);
    private final AccountController controller = new AccountController(account);

    private final JTextField nameField = readOnly(account.getClientName());
    private final JTextField numberField = readOnly(account.getAccountNumber());
    private final JTextField balanceField = readOnly("");
    private final JTextField amountField = new JTextField("100", 10);
    private final JComboBox<String> targetBox = new JComboBox<>(new String[]{
            "987654321 - Jane Roe (Verified)", "555000111 - Old Client (Closed)"});
    private final JLabel statusLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel notification = new JLabel(" ", SwingConstants.CENTER);
    private final DefaultListModel<String> statementModel = new DefaultListModel<>();
    private final Map<Action, JButton> actionButtons = new EnumMap<>(Action.class);
    private final Map<AccountEvent, JButton> eventButtons = new EnumMap<>(AccountEvent.class);
    private final DiagramPanel diagram = new DiagramPanel();

    public StateDashboard() {
        super("Banking System - Account Lifecycle (State-Based Testing)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        root.setBackground(new Color(0xF4F6F8));
        root.add(buildClientPanel(), BorderLayout.WEST);
        root.add(buildRightPanel(), BorderLayout.CENTER);
        setContentPane(root);

        refresh(null, true);
        pack();
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------ layout

    private JPanel buildClientPanel() {
        JPanel p = card("Client Account");
        p.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;

        addRow(p, c, 0, "Client Name:", nameField);
        addRow(p, c, 1, "Account Number:", numberField);
        addRow(p, c, 2, "Balance:", balanceField);
        addRow(p, c, 3, "Amount:", amountField);
        addRow(p, c, 4, "Transfer to:", targetBox);

        statusLabel.setOpaque(true);
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD, 16f));
        statusLabel.setBorder(new EmptyBorder(6, 6, 6, 6));
        c.gridx = 0; c.gridy = 5; c.gridwidth = 2;
        p.add(statusLabel, c);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 6, 6));
        buttons.setOpaque(false);
        for (Action a : Action.values()) {
            JButton b = new JButton(a.label());
            b.addActionListener(e -> onAction(a));
            actionButtons.put(a, b);
            buttons.add(b);
        }
        c.gridy = 6;
        p.add(buttons, c);

        notification.setOpaque(true);
        notification.setBackground(Color.WHITE);
        notification.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY), new EmptyBorder(8, 6, 8, 6)));
        notification.setPreferredSize(new Dimension(330, 40));
        c.gridy = 7;
        p.add(notification, c);

        JList<String> statement = new JList<>(statementModel);
        statement.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        JScrollPane sp = new JScrollPane(statement);
        sp.setPreferredSize(new Dimension(330, 150));
        sp.setBorder(BorderFactory.createTitledBorder("Statement / transition log"));
        c.gridy = 8;
        p.add(sp, c);
        return p;
    }

    private JPanel buildRightPanel() {
        JPanel right = new JPanel(new BorderLayout(8, 8));
        right.setOpaque(false);

        JPanel admin = card("Admin - lifecycle events");
        admin.setLayout(new GridLayout(1, 4, 6, 6));
        for (AccountEvent ev : AccountEvent.values()) {
            JButton b = new JButton(ev.label());
            b.addActionListener(e -> onEvent(ev));
            eventButtons.put(ev, b);
            admin.add(b);
        }
        right.add(admin, BorderLayout.NORTH);

        JPanel diag = card("State diagram (current state highlighted, legal exits in green)");
        diag.setLayout(new BorderLayout());
        diag.add(diagram, BorderLayout.CENTER);
        right.add(diag, BorderLayout.CENTER);
        return right;
    }

    // ------------------------------------------------------------------ behaviour

    private void onAction(Action a) {
        double amount;
        try {
            amount = Double.parseDouble(amountField.getText().trim());
        } catch (NumberFormatException ex) {
            if (a != Action.VIEW_STATEMENT) {
                refresh("Invalid amount: please enter a number", false);
                return;
            }
            amount = 0;
        }
        String msg = switch (a) {
            case DEPOSIT -> controller.deposit(amount);
            case WITHDRAW -> controller.withdraw(amount);
            case TRANSFER -> controller.transfer(targetBox.getSelectedIndex() == 0 ? janeVerified : oldClosed, amount);
            case VIEW_STATEMENT -> "Statement: " + account.viewStatement().size() + " entries";
        };
        refresh(msg, msg.contains("successful") || msg.startsWith("Statement"));
    }

    private void onEvent(AccountEvent ev) {
        String msg = controller.fire(ev);
        refresh(msg, !msg.startsWith("Illegal"));
    }

    private void refresh(String message, boolean success) {
        balanceField.setText(String.format("$%,.2f", account.getBalance()));
        statusLabel.setText("Status: " + account.getStatus());
        statusLabel.setBackground(stateColor(account.getState()));
        for (var e : actionButtons.entrySet()) e.getValue().setEnabled(controller.isButtonEnabled(e.getKey()));
        for (var e : eventButtons.entrySet()) e.getValue().setEnabled(controller.isEventEnabled(e.getKey()));
        if (message != null) {
            notification.setText(message);
            notification.setForeground(success ? OK : ERR);
        }
        statementModel.clear();
        account.viewStatement().forEach(statementModel::addElement);
        diagram.repaint();
    }

    static Color stateColor(AccountState s) {
        return switch (s) {
            case UNVERIFIED -> new Color(0xE0E0E0);
            case VERIFIED -> new Color(0xC8E6C9);
            case SUSPENDED -> new Color(0xFFE0B2);
            case CLOSED -> new Color(0xFFCDD2);
        };
    }

    // ------------------------------------------------------------------ state diagram

    private class DiagramPanel extends JPanel {
        private final Map<AccountState, Rectangle> nodes = new EnumMap<>(AccountState.class);

        DiagramPanel() {
            setPreferredSize(new Dimension(460, 430));
            setBackground(Color.WHITE);
            nodes.put(AccountState.UNVERIFIED, new Rectangle(60, 30, 140, 50));
            nodes.put(AccountState.VERIFIED, new Rectangle(60, 170, 140, 50));
            nodes.put(AccountState.SUSPENDED, new Rectangle(280, 170, 140, 50));
            nodes.put(AccountState.CLOSED, new Rectangle(170, 330, 140, 50));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            AccountState cur = account.getState();

            // initial-state marker
            g.setColor(Color.BLACK);
            g.fillOval(22, 48, 14, 14);
            arrow(g, new Point(36, 55), new Point(60, 55), false);

            edge(g, cur, AccountState.UNVERIFIED, AccountEvent.VERIFY, AccountState.VERIFIED,
                    pt(130, 80), pt(130, 170), null, pt(138, 130));
            edge(g, cur, AccountState.VERIFIED, AccountEvent.VIOLATION, AccountState.SUSPENDED,
                    pt(200, 185), pt(280, 185), null, pt(205, 178));
            edge(g, cur, AccountState.SUSPENDED, AccountEvent.APPEAL, AccountState.VERIFIED,
                    pt(280, 210), pt(200, 210), pt(240, 245), pt(220, 258));
            edge(g, cur, AccountState.VERIFIED, AccountEvent.ADMIN_ACTION, AccountState.CLOSED,
                    pt(130, 220), pt(200, 330), null, pt(175, 275));
            edge(g, cur, AccountState.UNVERIFIED, AccountEvent.ADMIN_ACTION, AccountState.CLOSED,
                    pt(60, 65), pt(170, 355), pt(0, 310), pt(20, 355));
            edge(g, cur, AccountState.SUSPENDED, AccountEvent.ADMIN_ACTION, AccountState.CLOSED,
                    pt(350, 220), pt(280, 330), null, pt(325, 290));

            for (var e : nodes.entrySet()) {
                Rectangle r = e.getValue();
                boolean active = e.getKey() == cur;
                g.setColor(active ? stateColor(e.getKey()) : Color.WHITE);
                g.fillRoundRect(r.x, r.y, r.width, r.height, 20, 20);
                g.setColor(active ? Color.BLACK : Color.DARK_GRAY);
                g.setStroke(new BasicStroke(active ? 3.5f : 1.5f));
                g.drawRoundRect(r.x, r.y, r.width, r.height, 20, 20);
                if (e.getKey().isFinal()) {
                    g.setStroke(new BasicStroke(1f));
                    g.drawRoundRect(r.x + 4, r.y + 4, r.width - 8, r.height - 8, 14, 14);
                }
                g.setFont(getFont().deriveFont(active ? Font.BOLD : Font.PLAIN, 15f));
                FontMetrics fm = g.getFontMetrics();
                String t = e.getKey().label();
                g.drawString(t, r.x + (r.width - fm.stringWidth(t)) / 2, r.y + 31);
            }

            g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
            g.setColor(Color.DARK_GRAY);
            g.drawString("Allowed in " + cur.label() + ": " + AccountStateMachine.allowedActions(cur)
                    .stream().map(Action::label).toList(), 10, 415);
        }

        private void edge(Graphics2D g, AccountState cur, AccountState from, AccountEvent ev, AccountState to,
                          Point a, Point b, Point ctrl, Point labelAt) {
            boolean live = from == cur && AccountStateMachine.next(from, ev).orElse(null) == to;
            g.setColor(live ? OK : new Color(0x777777));
            g.setStroke(new BasicStroke(live ? 3f : 1.5f));
            if (ctrl == null) {
                arrow(g, a, b, true);
            } else {
                Path2D p = new Path2D.Double();
                p.moveTo(a.x, a.y);
                p.quadTo(ctrl.x, ctrl.y + 30, b.x, b.y);
                g.draw(p);
                head(g, new Point(ctrl.x - 20, ctrl.y + 10), b);
            }
            g.setFont(getFont().deriveFont(live ? Font.BOLD : Font.PLAIN, 13f));
            g.drawString(ev.label(), labelAt.x, labelAt.y);
        }

        private void arrow(Graphics2D g, Point a, Point b, boolean keepStroke) {
            if (!keepStroke) g.setStroke(new BasicStroke(1.5f));
            g.drawLine(a.x, a.y, b.x, b.y);
            head(g, a, b);
        }

        private void head(Graphics2D g, Point from, Point to) {
            double ang = Math.atan2(to.y - from.y, to.x - from.x);
            int len = 11;
            Polygon h = new Polygon();
            h.addPoint(to.x, to.y);
            h.addPoint((int) (to.x - len * Math.cos(ang - 0.4)), (int) (to.y - len * Math.sin(ang - 0.4)));
            h.addPoint((int) (to.x - len * Math.cos(ang + 0.4)), (int) (to.y - len * Math.sin(ang + 0.4)));
            g.fillPolygon(h);
        }

        private Point pt(int x, int y) {
            return new Point(x, y);
        }
    }

    // ------------------------------------------------------------------ helpers

    private static JTextField readOnly(String text) {
        JTextField f = new JTextField(text, 14);
        f.setEditable(false);
        return f;
    }

    private static JPanel card(String title) {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0x9E9E9E)), title);
        tb.setTitleFont(tb.getTitleFont() == null ? new Font(Font.SANS_SERIF, Font.BOLD, 13)
                : tb.getTitleFont().deriveFont(Font.BOLD, 13f));
        p.setBorder(BorderFactory.createCompoundBorder(tb, new EmptyBorder(6, 6, 6, 6)));
        return p;
    }

    private static void addRow(JPanel p, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridwidth = 1;
        c.gridx = 0; c.gridy = row; c.weightx = 0;
        p.add(new JLabel(label), c);
        c.gridx = 1; c.weightx = 1;
        p.add(field, c);
    }

    // ------------------------------------------------------------------ screenshot demo

    /** Clicks through the main state scenarios and saves one PNG per step. */
    private void captureDemo(File dir) throws Exception {
        dir.mkdirs();
        snap(dir, "gui-01-unverified");                                   // SC01

        click(eventButtons.get(AccountEvent.VERIFY));                      // SC02
        amountField.setText("200");
        click(actionButtons.get(Action.DEPOSIT));
        snap(dir, "gui-02-verified-deposit");

        click(eventButtons.get(AccountEvent.VIOLATION));                   // SC03
        amountField.setText("50");
        // Withdraw is disabled in Suspended, so call the controller as a direct request would.
        SwingUtilities.invokeAndWait(() -> refresh(controller.withdraw(50), false));
        snap(dir, "gui-03-suspended-withdraw-blocked");

        click(eventButtons.get(AccountEvent.APPEAL));                      // SC04
        amountField.setText("100");
        click(actionButtons.get(Action.WITHDRAW));
        snap(dir, "gui-04-appeal-back-to-verified");

        targetBox.setSelectedIndex(1);                                    // SC11
        click(actionButtons.get(Action.TRANSFER));
        snap(dir, "gui-05-transfer-to-closed-rejected");

        click(eventButtons.get(AccountEvent.ADMIN_ACTION));               // SC05
        SwingUtilities.invokeAndWait(() -> refresh(controller.deposit(100), false));
        snap(dir, "gui-06-closed-deposit-rejected");

        SwingUtilities.invokeAndWait(() -> onEvent(AccountEvent.APPEAL)); // SC22
        snap(dir, "gui-07-closed-illegal-appeal");
    }

    private void click(AbstractButton b) throws Exception {
        SwingUtilities.invokeAndWait(b::doClick);
    }

    private void snap(File dir, String name) throws Exception {
        BufferedImage[] img = new BufferedImage[1];
        SwingUtilities.invokeAndWait(() -> {
            JComponent c = (JComponent) getContentPane();
            img[0] = new BufferedImage(c.getWidth(), c.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img[0].createGraphics();
            c.printAll(g);
            g.dispose();
        });
        ImageIO.write(img[0], "png", new File(dir, name + ".png"));
        System.out.println("saved " + name + ".png  (state=" + account.getStatus()
                + ", balance=" + account.getBalance() + ", message=\"" + notification.getText() + "\")");
    }

    public static void main(String[] args) throws Exception {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // default look and feel is fine
        }
        StateDashboard[] ref = new StateDashboard[1];
        SwingUtilities.invokeAndWait(() -> {
            ref[0] = new StateDashboard();
            ref[0].setVisible(true);
        });
        if (args.length == 2 && args[0].equals("--screenshots")) {
            ref[0].captureDemo(new File(args[1]));
            SwingUtilities.invokeAndWait(ref[0]::dispose);
            System.exit(0);
        }
    }
}
