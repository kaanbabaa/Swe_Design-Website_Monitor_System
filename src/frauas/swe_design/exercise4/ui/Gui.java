package frauas.swe_design.exercise4.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import frauas.swe_design.exercise4.controller.Controller;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Gui extends JFrame {

    private Controller controller;

    // --- LEFT PANEL COMPONENTS (Users) ---
    private DefaultListModel<String> userListModel;
    private JList<String> userList;
    private JTextField nameField, emailField, phoneField;

    // --- RIGHT PANEL COMPONENTS (Subscriptions) ---
    private DefaultTableModel tableModel;
    private JTable subscriptionsTable;
    private JTextField urlField, freqField;
    private JCheckBox emailCheck; // Kept as a checkbox for future extensions (e.g., Telegram)
    private JLabel statusLabel;

    public Gui(Controller controller) {
        this.controller = controller;

        setTitle("Website Monitor - Admin Console");
        setSize(1050, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ==========================================
        // LEFT PANEL: USER MANAGEMENT (Master)
        // ==========================================
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setPreferredSize(new Dimension(250, 0));
        leftPanel.setBorder(BorderFactory.createTitledBorder("1. Manage Users"));

        JPanel userForm = new JPanel(new GridLayout(4, 1, 2, 2));
        nameField = new JTextField("Kaan");
        emailField = new JTextField("kaandeg@gmail.com");
        phoneField = new JTextField("+491234567890");
        JButton btnRegister = new JButton("Add User");

        userForm.add(createInputRow("Name:", nameField));
        userForm.add(createInputRow("Email:", emailField));
        userForm.add(createInputRow("Phone:", phoneField));
        userForm.add(btnRegister);

        userListModel = new DefaultListModel<>();
        userList = new JList<>(userListModel);
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane userScroll = new JScrollPane(userList);

        leftPanel.add(userForm, BorderLayout.NORTH);
        leftPanel.add(userScroll, BorderLayout.CENTER);

        // ==========================================
        // RIGHT PANEL: SUBSCRIPTION MANAGEMENT (Detail)
        // ==========================================
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBorder(BorderFactory.createTitledBorder("2. Manage Subscriptions for Selected User"));

        // Table Setup
        String[] columns = {"Sub ID", "Website URL", "Notify Freq (Min)", "Notifiers"};
        tableModel = new DefaultTableModel(columns, 0);
        subscriptionsTable = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(subscriptionsTable);

        // Action Buttons (
        JPanel tableActionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnModifySub = new JButton("Modify Selected (Freq & Notifiers only)");
        JButton btnCancelSub = new JButton("Delete Selected");
        tableActionPanel.add(btnModifySub);
        tableActionPanel.add(btnCancelSub);

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.add(tableScroll, BorderLayout.CENTER);
        tableContainer.add(tableActionPanel, BorderLayout.SOUTH);

        // Subscription Form (Inputs with Checkbox for future scalability)
        JPanel addSubPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addSubPanel.setBorder(BorderFactory.createTitledBorder("Subscription Details (Select a row to autofill)"));
        urlField = new JTextField("https://example.com", 20);
        freqField = new JTextField("1", 3);
        emailCheck = new JCheckBox("Email", true); 
        JButton btnCreateSub = new JButton("Add New Subscription");

        addSubPanel.add(new JLabel("URL:")); 
        addSubPanel.add(urlField);
        addSubPanel.add(new JLabel("Freq:")); 
        addSubPanel.add(freqField);
        addSubPanel.add(new JLabel("Notifiers:"));
        addSubPanel.add(emailCheck); // Ready for future checkboxes here
        addSubPanel.add(btnCreateSub);

        rightPanel.add(tableContainer, BorderLayout.CENTER);
        rightPanel.add(addSubPanel, BorderLayout.SOUTH);

        // ==========================================
        // BOTTOM PANEL: STATUS BAR
        // ==========================================
        statusLabel = new JLabel(" System Ready. Please add a user first.");
        statusLabel.setForeground(Color.BLUE);
        statusLabel.setBorder(BorderFactory.createEtchedBorder());

        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        // ==========================================
        // EVENT LISTENERS (Actions)
        // ==========================================

        // 1. Add User Action
        btnRegister.addActionListener(e -> {
            String email = emailField.getText();
            String result = controller.registerUser(nameField.getText(), email, phoneField.getText());
            updateStatus(result);
            if (result.startsWith("SUCCESS")) {
                userListModel.addElement(email);
                userList.setSelectedValue(email, true);
            }
        });

        // 2. Load Dashboard when User is Selected
        userList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                refreshTable();
            }
        });

        // 3. AUTO-FILL: When a table row is clicked, populate the text fields
        subscriptionsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && subscriptionsTable.getSelectedRow() != -1) {
                int selectedRow = subscriptionsTable.getSelectedRow();
                urlField.setText(tableModel.getValueAt(selectedRow, 1).toString());
                freqField.setText(tableModel.getValueAt(selectedRow, 2).toString());
                
                // Read the notifiers string from the table and check/uncheck the box
                String notifiersStr = tableModel.getValueAt(selectedRow, 3).toString();
                emailCheck.setSelected(notifiersStr.contains("Email"));
            }
        });

        // 4. Create Subscription Action
        btnCreateSub.addActionListener(e -> {
            String selectedEmail = userList.getSelectedValue();
            if (selectedEmail == null) {
                updateStatus("Error: Select a user from the left list first!");
                return;
            }
            try {
                int freq = Integer.parseInt(freqField.getText());
                
                // Read from checkboxes
                List<String> notifiers = new ArrayList<>();
                if (emailCheck.isSelected()) {
                    notifiers.add("Email"); 
                }

                if (notifiers.isEmpty()) {
                    updateStatus("Error: You must select at least one notifier!");
                    return;
                }

                String result = controller.createSubscription(selectedEmail, urlField.getText(), freq, notifiers);
                updateStatus(result);
                refreshTable();
            } catch (NumberFormatException ex) {
                updateStatus("Error: Frequency must be a number!");
            }
        });

        // 5. Delete Subscription Action
        btnCancelSub.addActionListener(e -> {
            String selectedEmail = userList.getSelectedValue();
            int selectedRow = subscriptionsTable.getSelectedRow();
            if (selectedEmail == null || selectedRow == -1) {
                updateStatus("Error: Select a user and a subscription from the table to delete.");
                return;
            }
            String subId = (String) tableModel.getValueAt(selectedRow, 0);
            String result = controller.cancelSubscription(selectedEmail, subId);
            updateStatus(result);
            refreshTable();
            
            // Clear text fields after deletion
            urlField.setText("");
            freqField.setText("1");
            emailCheck.setSelected(true);
        });

        // 6. Modify Subscription Action
        btnModifySub.addActionListener(e -> {
            int selectedRow = subscriptionsTable.getSelectedRow();
            if (selectedRow == -1) {
                updateStatus("Error: Select a subscription from the table to modify.");
                return;
            }
            try {
                String subId = (String) tableModel.getValueAt(selectedRow, 0);
                int freq = Integer.parseInt(freqField.getText());
                
                // Update notifiers based on checkbox state
                List<String> notifiers = new ArrayList<>();
                if (emailCheck.isSelected()) {
                    notifiers.add("Email");
                }
                
                if (notifiers.isEmpty()) {
                    updateStatus("Error: You must select at least one notifier!");
                    return;
                }

                // URL change in UI is ignored intentionally by architecture, only freq & notifiers are updated.
                String result = controller.modifySubscription(subId, freq, notifiers);
                updateStatus(result);
                refreshTable();
            } catch (NumberFormatException ex) {
                updateStatus("Error: Frequency must be a number!");
            }
        });
    }

    
    // Refreshes the JTable with the selected user's active subscriptions.
    private void refreshTable() {
        String selectedEmail = userList.getSelectedValue();
        tableModel.setRowCount(0); 

        if (selectedEmail == null) return;

        List<String[]> subsData = controller.getUserSubscriptionsAsStrings(selectedEmail);
        
        for (String[] rowData : subsData) {
            tableModel.addRow(rowData);
        }
    }

    
    //  Helper to align input forms cleanly.
     
    private JPanel createInputRow(String label, Component comp) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(label), BorderLayout.WEST);
        panel.add(comp, BorderLayout.CENTER);
        return panel;
    }

    
    //  Updates the status bar with success (green) or error (red) messages.
     
    private void updateStatus(String msg) {
        statusLabel.setText(" Status: " + msg);
        statusLabel.setForeground(msg.startsWith("Error") ? Color.RED : new Color(0, 100, 0));
    }
}