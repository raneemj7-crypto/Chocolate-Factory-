/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package chocolatefactorygui;

/**
 *
 * @author raneemjehad
 */


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ChocolateFactoryGUI extends JFrame {

    private String userType;
    private JTable table;
    private DefaultTableModel model;

    public ChocolateFactoryGUI(String userType) {
        this.userType = userType;
        setTitle("Chocolate Factory - " + userType.toUpperCase() + " Interface");
        setSize(800, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setupUI();
        setVisible(true);
    }

    private void setupUI() {
        JPanel panel = new JPanel(new BorderLayout());

        model = new DefaultTableModel();
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel();
        JButton viewBtn = new JButton("View ChocolateTypes");
        controlPanel.add(viewBtn);

        // Buttons for employee
        if (userType.equals("employee")) {
            JButton addBtn = new JButton("Add Chocolate");
            JButton delBtn = new JButton("Delete Chocolate");
            JButton viewOrdersBtn = new JButton("View Orders");
            JButton viewSuppliersBtn = new JButton("View Suppliers");  // Button for suppliers

            controlPanel.add(addBtn);
            controlPanel.add(delBtn);
            controlPanel.add(viewOrdersBtn);
            controlPanel.add(viewSuppliersBtn);  // Add the button to view suppliers

            addBtn.addActionListener(e -> addChocolate());
            delBtn.addActionListener(e -> deleteChocolate());
            viewOrdersBtn.addActionListener(e -> loadOrders(true));  // Employee can view all orders
            viewSuppliersBtn.addActionListener(e -> loadSuppliers());  // Show suppliers

        } else if (userType.equals("customer")) {
            JButton viewOrdersBtn = new JButton("View My Orders");
            controlPanel.add(viewOrdersBtn);
            viewOrdersBtn.addActionListener(e -> loadCustomerOrders());
        }

        viewBtn.addActionListener(e -> loadChocolateTypes());
        panel.add(controlPanel, BorderLayout.SOUTH);
        add(panel);
    }

    private void loadChocolateTypes() {
        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM ChocolateTypes")) {

            ResultSetMetaData meta = rs.getMetaData();
            int columns = meta.getColumnCount();

            model.setRowCount(0);
            model.setColumnCount(0);

            // Set table column names
            for (int i = 1; i <= columns; i++) {
                model.addColumn(meta.getColumnName(i));
            }

            while (rs.next()) {
                Object[] row = new Object[columns];
                for (int i = 1; i <= columns; i++) {
                    row[i - 1] = rs.getObject(i);
                }
                model.addRow(row);
            }

        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void loadOrders(boolean isEmployee) {
        String query = isEmployee ? "SELECT * FROM Orders" : "SELECT * FROM Orders WHERE CustomerID = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(query)) {

            if (!isEmployee) {
                int customerId = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter your CustomerID:"));
                stmt.setInt(1, customerId);
            }

            ResultSet rs = stmt.executeQuery();
            ResultSetMetaData meta = rs.getMetaData();
            int columns = meta.getColumnCount();

            model.setRowCount(0);
            model.setColumnCount(0);

            for (int i = 1; i <= columns; i++) {
                model.addColumn(meta.getColumnName(i));
            }

            while (rs.next()) {
                Object[] row = new Object[columns];
                for (int i = 1; i <= columns; i++) {
                    row[i - 1] = rs.getObject(i);
                }
                model.addRow(row);
            }

        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void loadCustomerOrders() {
        int customerId = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter your CustomerID to view orders:"));
        String query = "SELECT * FROM Orders WHERE CustomerID = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(query)) {

            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            ResultSetMetaData meta = rs.getMetaData();
            int columns = meta.getColumnCount();

            model.setRowCount(0);
            model.setColumnCount(0);

            for (int i = 1; i <= columns; i++) {
                model.addColumn(meta.getColumnName(i));
            }

            while (rs.next()) {
                Object[] row = new Object[columns];
                for (int i = 1; i <= columns; i++) {
                    row[i - 1] = rs.getObject(i);
                }
                model.addRow(row);
            }

        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void loadSuppliers() {
        String query = "SELECT * FROM Suppliers";  // Query to get all suppliers

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            ResultSetMetaData meta = rs.getMetaData();
            int columns = meta.getColumnCount();

            model.setRowCount(0);
            model.setColumnCount(0);

            // Set table column names
            for (int i = 1; i <= columns; i++) {
                model.addColumn(meta.getColumnName(i));
            }

            while (rs.next()) {
                Object[] row = new Object[columns];
                for (int i = 1; i <= columns; i++) {
                    row[i - 1] = rs.getObject(i);
                }
                model.addRow(row);
            }

        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void addChocolate() {
        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField category = new JTextField();
        JTextField price = new JTextField();
        JTextField stock = new JTextField();

        Object[] fields = {
                "ChocolateID:", id,
                "Name:", name,
                "Category (Solid/Filled/Mixed):", category,
                "PricePerUnit:", price,
                "StockQuantity:", stock
        };

        int result = JOptionPane.showConfirmDialog(this, fields, "Add Chocolate", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String query = "INSERT INTO ChocolateTypes VALUES (?, ?, ?, ?, ?)";
            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, Integer.parseInt(id.getText()));
                ps.setString(2, name.getText());
                ps.setString(3, category.getText());
                ps.setDouble(4, Double.parseDouble(price.getText()));
                ps.setInt(5, Integer.parseInt(stock.getText()));

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Chocolate added!");
                loadChocolateTypes();
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void deleteChocolate() {
        String input = JOptionPane.showInputDialog(this, "Enter ChocolateID to delete:");
        if (input != null && !input.isEmpty()) {
            String query = "DELETE FROM ChocolateTypes WHERE ChocolateID = ?";
            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, Integer.parseInt(input));
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Chocolate deleted.");
                    loadChocolateTypes();
                } else {
                    JOptionPane.showMessageDialog(this, "No chocolate found with that ID.");
                }

            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, "Error: " + message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        String[] options = {"employee", "customer"};
        String userType = (String) JOptionPane.showInputDialog(null, "Login as:", "Login",
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

        if (userType != null) {
            SwingUtilities.invokeLater(() -> new ChocolateFactoryGUI(userType));
        }
    }
}

/*import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ChocolateFactoryGUI extends JFrame {

    private String userType;
    private JTable table;
    private DefaultTableModel model;

    public ChocolateFactoryGUI(String userType) {
        this.userType = userType;
        setTitle("Chocolate Factory - " + userType.toUpperCase() + " Interface");
        setSize(800, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setupUI();
        setVisible(true);
    }

    private void setupUI() {
        JPanel panel = new JPanel(new BorderLayout());

        model = new DefaultTableModel();
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel();
        JButton viewBtn = new JButton("View ChocolateTypes");
        controlPanel.add(viewBtn);

        if (userType.equals("admin")) {
            JButton addBtn = new JButton("Add Chocolate");
            JButton delBtn = new JButton("Delete Chocolate");
            controlPanel.add(addBtn);
            controlPanel.add(delBtn);

            addBtn.addActionListener(e -> addChocolate());
            delBtn.addActionListener(e -> deleteChocolate());
        }

        viewBtn.addActionListener(e -> loadChocolateTypes());
        panel.add(controlPanel, BorderLayout.SOUTH);
        add(panel);
    }

    private void loadChocolateTypes() {
        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM ChocolateTypes")) {

            ResultSetMetaData meta = rs.getMetaData();
            int columns = meta.getColumnCount();

            model.setRowCount(0);
            model.setColumnCount(0);

            for (int i = 1; i <= columns; i++) {
                model.addColumn(meta.getColumnName(i));
            }

            while (rs.next()) {
                Object[] row = new Object[columns];
                for (int i = 1; i <= columns; i++) {
                    row[i - 1] = rs.getObject(i);
                }
                model.addRow(row);
            }

        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void addChocolate() {
        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField category = new JTextField();
        JTextField price = new JTextField();
        JTextField stock = new JTextField();

        Object[] fields = {
                "ChocolateID:", id,
                "Name:", name,
                "Category (Solid/Filled/Mixed):", category,
                "PricePerUnit:", price,
                "StockQuantity:", stock
        };

        int result = JOptionPane.showConfirmDialog(this, fields, "Add Chocolate", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String query = "INSERT INTO ChocolateTypes VALUES (?, ?, ?, ?, ?)";
            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, Integer.parseInt(id.getText()));
                ps.setString(2, name.getText());
                ps.setString(3, category.getText());
                ps.setDouble(4, Double.parseDouble(price.getText()));
                ps.setInt(5, Integer.parseInt(stock.getText()));

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Chocolate added!");
                loadChocolateTypes();
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void deleteChocolate() {
        String input = JOptionPane.showInputDialog(this, "Enter ChocolateID to delete:");
        if (input != null && !input.isEmpty()) {
            String query = "DELETE FROM ChocolateTypes WHERE ChocolateID = ?";
            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, Integer.parseInt(input));
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Chocolate deleted.");
                    loadChocolateTypes();
                } else {
                    JOptionPane.showMessageDialog(this, "No chocolate found with that ID.");
                }

            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, "Error: " + message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        String[] options = {"admin", "user"};
        String userType = (String) JOptionPane.showInputDialog(null, "Login as:", "Login",
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

        if (userType != null) {
            SwingUtilities.invokeLater(() -> new ChocolateFactoryGUI(userType));
        }
    }
}*/




