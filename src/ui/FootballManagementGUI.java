package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import model.Player;
import service.PlayerService;

public class FootballManagementGUI extends JFrame {
    private static final Color BG = new Color(232, 237, 240);
    private static final Color INK = new Color(27, 32, 36);
    private static final Color MUTED = new Color(100, 110, 116);
    private static final Color FIELD = new Color(243, 245, 246);
    private static final Color GREEN = new Color(222, 237, 211);
    private static final Color PEACH = new Color(250, 226, 202);
    private static final Color BLUE = new Color(220, 227, 249);
    private static final Color RED = new Color(156, 53, 39);

    private final PlayerService service = new PlayerService();
    private final JTextField jersey = new JTextField();
    private final JTextField name = new JTextField();
    private final JComboBox<String> position = new JComboBox<>(
        new String[]{"Goalkeeper", "Defender", "Midfielder", "Forward"});

    private final JLabel total = label("0", 30, Font.BOLD, INK);
    private final JLabel available = label("0", 30, Font.BOLD, INK);
    private final JLabel injured = label("0", 30, Font.BOLD, INK);
    private final JLabel selected = label("Selected for team: 0/" + PlayerService.MAX_TEAM_PLAYERS, 13, Font.BOLD, INK);

    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Jersey", "Name", "Position", "Status", "Recovery date", "In team"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);

    public FootballManagementGUI() {
        setTitle("Football Squad Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 720);
        setMinimumSize(new Dimension(1040, 660));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(20, 24, 20, 24));
        setContentPane(root);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(label("Football Squad Management", 27, Font.BOLD, INK), BorderLayout.WEST);
        header.add(label("JAVA OOP  /  STUDENT PROJECT", 11, Font.BOLD, MUTED), BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(16, 0));
        content.setOpaque(false);
        root.add(content, BorderLayout.CENTER);

        // Left: player information and action buttons.
        JPanel left = card(Color.WHITE, 24);
        left.setPreferredSize(new Dimension(334, 0));
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        content.add(left, BorderLayout.WEST);

        stack(left, label("Player details", 23, Font.BOLD, INK), 4);
        stack(left, label("Manage your squad and player eligibility.", 12, Font.PLAIN, MUTED), 16);
        field(left, "Jersey number", jersey);
        field(left, "Player name", name);
        field(left, "Position", position);

        JPanel edit = new JPanel(new GridLayout(2, 2, 8, 8));
        edit.setOpaque(false);
        button(edit, "Add Player", INK, Color.WHITE, () -> {
            service.addPlayer(new Player(readJersey(), readName(), readPosition()));
            message("Player added!");
        });
        button(edit, "Update", FIELD, INK, () -> {
            Player p = findPlayer();
            p.setName(readName());
            p.setPosition(readPosition());
            message("Player updated!");
        });
        button(edit, "Search", FIELD, INK, () -> {
            Player p = findPlayer();
            loadPlayer(p);
            message(p.getDetails());
        });
        button(edit, "Delete", FIELD, RED, () -> {
            Player p = findPlayer();
            if (JOptionPane.showConfirmDialog(this, "Delete this player?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                service.deletePlayer(p);
                clearFields();
            }
        });
        stack(left, edit, 15);
        stack(left, label("Injury & team selection", 15, Font.BOLD, INK), 8);

        JPanel actions = new JPanel(new GridLayout(2, 2, 8, 8));
        actions.setOpaque(false);
        button(actions, "Report Injury", PEACH, INK, () -> {
            Player p = findPlayer();
            String days = JOptionPane.showInputDialog(this, "Recovery days:");
            if (days != null) {
                p.reportInjury(Integer.parseInt(days.trim()));
                message("Player blocked until " + p.getRecoveryDate() + " and clearance.");
            }
        });
        button(actions, "Recovery Clearance", GREEN, INK, () -> {
            Player p = findPlayer();
            if (JOptionPane.showConfirmDialog(this, "Medical clearance received?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                message(p.recover() ? "Player available!" : "Recovery not cleared.");
            }
        });
        button(actions, "Select for Team", BLUE, INK, () -> {
            service.selectPlayer(readJersey());
            message("Player selected!");
        });
        button(actions, "Remove from Team", FIELD, INK, () -> findPlayer().removeFromTeam());
        stack(left, actions, 8);
        JPanel clear = new JPanel(new GridLayout(1, 1));
        clear.setOpaque(false);
        button(clear, "Clear fields", FIELD, MUTED, this::clearFields);
        stack(left, clear, 0);
        left.add(Box.createVerticalGlue());

        // Right: summary and player records.
        JPanel right = card(new Color(248, 249, 250), 24);
        right.setLayout(new BorderLayout(0, 16));
        content.add(right, BorderLayout.CENTER);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        stack(top, label("Squad overview", 25, Font.BOLD, INK), 5);
        stack(top, label("Track player availability and team selection.", 13, Font.PLAIN, MUTED), 18);
        JPanel stats = new JPanel(new GridLayout(1, 3, 10, 0));
        stats.setOpaque(false);
        stats.add(statCard("Total players", total, BLUE));
        stats.add(statCard("Available", available, GREEN));
        stats.add(statCard("Unavailable", injured, PEACH));
        stack(top, stats, 18);
        JPanel tableTitle = new JPanel(new BorderLayout());
        tableTitle.setOpaque(false);
        tableTitle.add(label("Player records", 17, Font.BOLD, INK), BorderLayout.WEST);
        tableTitle.add(selected, BorderLayout.EAST);
        stack(top, tableTitle, 0);
        right.add(top, BorderLayout.NORTH);

        styleTable();
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(229, 233, 236)));
        scroll.getViewport().setBackground(Color.WHITE);
        right.add(scroll, BorderLayout.CENTER);

        JPanel notice = card(GREEN, 14);
        notice.setLayout(new BorderLayout(0, 4));
        notice.add(label("Injury-based selection", 13, Font.BOLD, INK), BorderLayout.NORTH);
        notice.add(label("Players need the full recovery period and medical clearance to rejoin.",
                11, Font.PLAIN, INK), BorderLayout.CENTER);
        right.add(notice, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                Player p = service.searchPlayer((Integer) model.getValueAt(row, 0));
                if (p != null) loadPlayer(p);
            }
        });
        refreshTable();
        setVisible(true);
    }

    // Styling helpers (GUI only).
    private static JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", style, size));
        l.setForeground(color);
        return l;
    }

    private static JPanel card(Color color, int padding) {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(padding, padding, padding, padding));
        return p;
    }

    private static void stack(JPanel p, JComponent c, int gap) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        p.add(c);
        if (gap > 0) p.add(Box.createVerticalStrut(gap));
    }

    private void field(JPanel parent, String title, JComponent input) {
        stack(parent, label(title, 12, Font.PLAIN, MUTED), 5);
        input.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        input.setBackground(FIELD);
        input.setForeground(INK);
        input.setBorder(new EmptyBorder(8, 10, 8, 10));
        input.setPreferredSize(new Dimension(240, 35));
        if (input instanceof JComboBox<?>) {
            ((JComboBox<?>) input).setFocusable(true);
        }
        stack(parent, input, 12);
    }

    private JPanel statCard(String title, JLabel value, Color color) {
        JPanel p = card(color, 14);
        p.setLayout(new BorderLayout(0, 6));
        p.add(label(title, 12, Font.BOLD, INK), BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    private void styleTable() {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(38);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(222, 232, 245));
        table.setSelectionForeground(INK);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setResizingAllowed(true);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean chosen, boolean focus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(
                        t, value, chosen, focus, row, col);
                l.setFont(new Font("Segoe UI", Font.BOLD, 11));
                l.setBackground(FIELD);
                l.setForeground(MUTED);
                l.setBorder(new EmptyBorder(0, 8, 0, 4));
                return l;
            }
        });
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean chosen, boolean focus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(
                        t, value, chosen, focus, row, col);
                l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                l.setBorder(new EmptyBorder(0, 8, 0, 4));
                l.setForeground(INK);
                l.setBackground(chosen ? t.getSelectionBackground()
                        : row % 2 == 0 ? Color.WHITE : new Color(250, 251, 252));
                if (col == 3) {
                    l.setFont(l.getFont().deriveFont(Font.BOLD, 11f));
                    String status = String.valueOf(value);
                    l.setForeground(status.equals("Available")
                            ? new Color(49, 104, 58) : RED);
                }
                return l;
            }
        });
        int[] widths = {55, 155, 96, 134, 110, 60};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private void button(JPanel panel, String text, Color bg, Color fg, Runnable action) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bg.darker()
                        : getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                if (isFocusOwner()) {
                    g2.setColor(MUTED);
                    g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 11));
        b.setForeground(fg);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setRolloverEnabled(true);
        b.setBorder(new EmptyBorder(0, 4, 0, 4));
        b.setPreferredSize(new Dimension(130, 34));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> {
            try {
                action.run();
            } catch (NumberFormatException ex) {
                message("Please enter a valid whole number.");
            } catch (IllegalArgumentException ex) {
                message(ex.getMessage());
            }
            refreshTable();
        });
        panel.add(b);
    }

    // Original application logic and service calls.
    private int readJersey() {
        int no = Integer.parseInt(jersey.getText().trim());
        if (no <= 0) throw new IllegalArgumentException("Jersey must be positive.");
        return no;
    }

    private String readName() {
        String value = name.getText().trim();
        if (value.isEmpty()) throw new IllegalArgumentException("Enter player name.");
        return value;
    }

    private String readPosition() { return (String) position.getSelectedItem(); }

    private Player findPlayer() {
        Player p = service.searchPlayer(readJersey());
        if (p == null) throw new IllegalArgumentException("Player not found!");
        return p;
    }

    private void loadPlayer(Player p) {
        jersey.setText(String.valueOf(p.getJersey()));
        name.setText(p.getName());
        position.setSelectedItem(p.getPosition());
    }

    private void clearFields() {
        jersey.setText("");
        name.setText("");
        position.setSelectedIndex(0);
        table.clearSelection();
    }

    private void refreshTable() {
        model.setRowCount(0);
        int count = 0, ready = 0, blocked = 0;
        for (Player p : service.getAllPlayers()) {
            model.addRow(new Object[]{p.getJersey(), p.getName(), p.getPosition(),
                p.getStatus(), p.getRecoveryDate() == null ? "-" : p.getRecoveryDate(),
                p.isSelected() ? "Yes" : "No"});
            count++;
            if (p.canPlay()) ready++; else blocked++;
        }
        total.setText(String.valueOf(count));
        available.setText(String.valueOf(ready));
        injured.setText(String.valueOf(blocked));
        selected.setText("Selected for team: " + service.getSelectedCount()
                + "/" + PlayerService.MAX_TEAM_PLAYERS);
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(this, text);
    }
}