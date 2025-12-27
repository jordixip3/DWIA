package com.dwia.ui;

import com.dwia.analysis.LeakDetectionEngine;
import com.dwia.core.TorClientManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DashboardFrame extends JFrame {

    private JTextField searchField;
    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private LeakDetectionEngine analysisEngine;
    private TorClientManager torManager;
    private JLabel statusLabel;

    public DashboardFrame() {
        analysisEngine = new LeakDetectionEngine();
        torManager = new TorClientManager("127.0.0.1", 9050);

        setTitle("DWIA - Dark Web Intelligence Analyzer");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(30, 30, 35));

        // Layout
        setLayout(new BorderLayout(10, 10));

        // --- Sidebar ---
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBackground(new Color(45, 45, 50));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JLabel menuLabel = new JLabel("Intelligence");
        menuLabel.setForeground(Color.WHITE);
        menuLabel.setFont(new Font("Arial", Font.BOLD, 18));
        sidebar.add(menuLabel);
        sidebar.add(Box.createVerticalStrut(30));

        addSidebarButton(sidebar, "Global Monitor");
        addSidebarButton(sidebar, "Credential Leaks");
        addSidebarButton(sidebar, "Threat Actors");
        addSidebarButton(sidebar, "Alerts Config");

        add(sidebar, BorderLayout.WEST);

        // --- Main Content ---
        JPanel mainContent = new JPanel(new BorderLayout(15, 15));
        mainContent.setBackground(new Color(30, 30, 35));
        mainContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Search Bar Area
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        searchField = new JTextField("@corporate-domain.com");
        searchField.setBackground(new Color(60, 60, 65));
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(Color.WHITE);
        searchField.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        searchField.setFont(new Font("Arial", Font.PLAIN, 16));

        JButton scanButton = new JButton("Run Intelligence Scan");
        scanButton.setBackground(new Color(255, 60, 60)); // Security Red
        scanButton.setForeground(Color.WHITE);
        scanButton.setFocusPainted(false);
        scanButton.addActionListener(e -> runScanner());

        searchPanel.add(new JLabel("Target Domain: "), BorderLayout.WEST);
        searchPanel.getComponent(0).setForeground(Color.LIGHT_GRAY);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(scanButton, BorderLayout.EAST);

        mainContent.add(searchPanel, BorderLayout.NORTH);

        // Results Table
        String[] columns = { "Severity", "Type", "Leak Identifier", "Sensitive Data Found", "Source" };
        tableModel = new DefaultTableModel(columns, 0);
        resultsTable = new JTable(tableModel);
        resultsTable.setBackground(new Color(45, 45, 50));
        resultsTable.setForeground(Color.WHITE);
        resultsTable.setFillsViewportHeight(true);
        resultsTable.setRowHeight(30);
        resultsTable.getTableHeader().setBackground(new Color(60, 60, 65));
        resultsTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(resultsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 105)));
        mainContent.add(scrollPane, BorderLayout.CENTER);

        // Status Bar
        statusLabel = new JLabel("Tor Proxy Status: Checking...");
        statusLabel.setForeground(Color.ORANGE);
        mainContent.add(statusLabel, BorderLayout.SOUTH);

        add(mainContent, BorderLayout.CENTER);

        // Verify Tor Connection on Startup
        checkTor();
    }

    private void addSidebarButton(JPanel parent, String text) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(180, 40));
        btn.setBackground(new Color(45, 45, 50));
        btn.setForeground(Color.GRAY);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        parent.add(btn);
        parent.add(Box.createVerticalStrut(5));
    }

    private void checkTor() {
        new Thread(() -> {
            boolean connected = torManager.testConnection();
            SwingUtilities.invokeLater(() -> {
                if (connected) {
                    statusLabel.setText("Tor Proxy Status: CONNECTED (ANONYMOUS)");
                    statusLabel.setForeground(new Color(100, 255, 100));
                } else {
                    statusLabel.setText("Tor Proxy Status: DISCONNECTED (Local Scan Only)");
                    statusLabel.setForeground(Color.RED);
                }
            });
        }).start();
    }

    private void runScanner() {
        String domain = searchField.getText().trim();
        tableModel.setRowCount(0);

        statusLabel.setText("Scanning Dark Web sources for leaks related to " + domain + "...");

        // Simulated Scan (since real .onions are transient)
        new Thread(() -> {
            try {
                Thread.sleep(2000); // Simulate network overhead

                // Example raw content from a "Dark Web Pastebin"
                String rawContent = "System Leak: user1@corporate-domain.com:Pass12345! \n" +
                        "Admin Credentials found in forum: root@corporate-domain.com:Super$ecret!";

                List<LeakDetectionEngine.LeakMatch> leaks = analysisEngine.scanContent(rawContent, domain);

                SwingUtilities.invokeLater(() -> {
                    for (LeakDetectionEngine.LeakMatch leak : leaks) {
                        tableModel.addRow(new Object[] {
                                leak.severity,
                                leak.type,
                                leak.identifier,
                                leak.data,
                                "onionv3://market5...onion"
                        });
                    }
                    statusLabel.setText("Intelligence scan complete. Found " + leaks.size() + " matches.");
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DashboardFrame().setVisible(true));
    }
}
