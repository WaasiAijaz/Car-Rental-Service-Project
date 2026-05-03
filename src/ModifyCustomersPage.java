import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class ModifyCustomersPage extends JFrame {
    private JPanel panel;
    private JLabel selectCustomerLabel;
    private JComboBox customerCB;
    private JLabel usernameLabel;
    private JTextField usernameTF;
    private JLabel fullNameLabel;
    private JTextField fullNameTF;
    private JLabel emailLabel;
    private JTextField emailTF;
    private JLabel phoneNumberLabel;
    private JTextField phoneNumberTF;
    private JButton updateButton;
    private JButton resetPasswordButton;
    private JButton deleteButton;
    private JButton cancelButton;
    private int accountId;
    public ModifyCustomersPage(int accountId) {
        this.accountId = accountId;
        setContentPane(panel);
        setTitle("Modify Customer Account");
        setBounds(600, 200, 500, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
        loadCustomers();
        setupActions();
    }

    private void loadCustomers() {
        try {
            String query =
                    "SELECT customers.customer_id, accounts.account_id, accounts.full_Name, accounts.username " +
                            "FROM customers " +
                            "JOIN accounts ON customers.account_id = accounts.account_id";
            PreparedStatement stm = Database.connection.prepareStatement(query);
            ResultSet result = stm.executeQuery();
            customerCB.removeAllItems();
            while (result.next()) {
                int accountIdFound = result.getInt("account_id");
                int customerIdFound = result.getInt("customer_id");
                String fullName = result.getString("full_Name");
                String username = result.getString("username");
                String label = customerIdFound + " - " + fullName + " (" + username + ")";
                customerCB.addItem(new Item(accountIdFound, label));
            }
            if (customerCB.getItemCount() > 0)
                loadDetails(((Item) customerCB.getItemAt(0)).id);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
    private void loadDetails(int targetAccountId) {
        try {
            String query = "SELECT username, full_Name, email, phone_number " +
                    "FROM accounts " +
                    "WHERE account_id = ?";
            PreparedStatement stm = Database.connection.prepareStatement(query);
            stm.setInt(1, targetAccountId);
            ResultSet result = stm.executeQuery();
            if (result.next()) {
                String user = result.getString("username");
                String name = result.getString("full_Name");
                String email = result.getString("email");
                String phone = result.getString("phone_number");
                usernameTF.setText(user == null ? "" : user);
                fullNameTF.setText(name == null ? "" : name);
                emailTF.setText(email == null ? "" : email);
                phoneNumberTF.setText(phone == null ? "" : phone);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
    private void setupActions() {
        customerCB.addActionListener(e ->
                loadDetails(((Item) customerCB.getSelectedItem()).id)
        );

        updateButton.addActionListener(e -> {
            try {
                Item selected = (Item) customerCB.getSelectedItem();
                String query = "UPDATE accounts " +
                        "SET username = ?, full_Name = ?, email = ?, phone_number = ? " +
                        "WHERE account_id = ?";
                PreparedStatement stm = Database.connection.prepareStatement(query);
                stm.setString(1, usernameTF.getText());
                stm.setString(2, fullNameTF.getText());
                stm.setString(3, emailTF.getText());
                stm.setString(4, phoneNumberTF.getText());
                stm.setInt(5, selected.id);
                stm.executeUpdate();
                JOptionPane.showMessageDialog(null, "Customer updated.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage());
            }
        });
        resetPasswordButton.addActionListener(e -> {
            try {
                Item selected = (Item) customerCB.getSelectedItem();
                PreparedStatement stm = Database.connection.prepareStatement(
                        "UPDATE accounts " +
                                "SET password_reset = TRUE " +
                                "WHERE account_id = ?");
                stm.setInt(1, selected.id);
                stm.executeUpdate();
                JOptionPane.showMessageDialog(null, "Password reset enabled.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage());
            }
        });
        deleteButton.addActionListener(e -> {
            try {
                Item selected = (Item) customerCB.getSelectedItem();
                PreparedStatement stm = Database.connection.prepareStatement(
                        "DELETE FROM accounts " +
                                "WHERE account_id = ?");
                stm.setInt(1, selected.id);
                stm.executeUpdate();
                JOptionPane.showMessageDialog(null, "Customer deleted.");
                loadCustomers();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage());
            }
        });
        cancelButton.addActionListener(e -> {
            new AdminsPage(accountId);
            dispose();
        });
    }
    private static class Item {
        int id;
        String label;
        Item(int id, String label) { this.id = id; this.label = label; }
        public String toString() { return label; }
    }
}