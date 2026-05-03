import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class ModifyEmployeePage extends JFrame {
    private JPanel panel;
    private JLabel selectEmployeeLabel;
    private JComboBox selectEmployeeCB;
    private JLabel usernameLabel;
    private JTextField usernameTF;
    private JLabel fullNameLabel;
    private JTextField fullNameTF;
    private JLabel emailLabel;
    private JTextField emailTF;
    private JLabel phoneNumberLabel;
    private JTextField phoneNumberTF;
    private JButton updateBottom;
    private JButton deleteButton;
    private JButton cancelButton;
    private JButton resetPasswordButton;
    private final int accountId;

    public ModifyEmployeePage(int accountId) {
        this.accountId = accountId;
        setContentPane(panel);
        setTitle("Modify Employee Account");
        setBounds(600, 200, 500, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
        loadEmployees();
        setupActions();
    }

    private void loadEmployees() {
        try {
            String query =
                    "SELECT employees.employee_id, accounts.account_id, accounts.full_Name, accounts.username " +
                            "FROM employees JOIN accounts ON employees.account_id = accounts.account_id";
            PreparedStatement stm = Database.connection.prepareStatement(query);
            ResultSet result = stm.executeQuery();
            selectEmployeeCB.removeAllItems();
            while (result.next()) {
                int accountIdFound = result.getInt("account_id");
                int employeeIdFound = result.getInt("employee_id");
                String fullName = result.getString("full_Name");
                String username = result.getString("username");
                String label = employeeIdFound + " - " + fullName + " (" + username + ")";
                selectEmployeeCB.addItem(new Item(accountIdFound, label));
            }

            if (selectEmployeeCB.getItemCount() > 0)
                loadDetails(((Item) selectEmployeeCB.getItemAt(0)).id);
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
        selectEmployeeCB.addActionListener(e ->
                loadDetails(((Item) selectEmployeeCB.getSelectedItem()).id)
        );

        updateBottom.addActionListener(e -> {
            try {
                Item selected = (Item) selectEmployeeCB.getSelectedItem();
                String query = "UPDATE accounts SET username = ?, full_Name = ?, email = ?, phone_number = ? " +
                        "WHERE account_id = ?";
                PreparedStatement stm = Database.connection.prepareStatement(query);
                stm.setString(1, usernameTF.getText());
                stm.setString(2, fullNameTF.getText());
                stm.setString(3, emailTF.getText());
                stm.setString(4, phoneNumberTF.getText());
                stm.setInt(5, selected.id);
                stm.executeUpdate();
                JOptionPane.showMessageDialog(null, "Employee updated.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage());
            }
        });

        resetPasswordButton.addActionListener(e -> {
            try {
                Item selected = (Item) selectEmployeeCB.getSelectedItem();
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
                Item selected = (Item) selectEmployeeCB.getSelectedItem();
                PreparedStatement stm = Database.connection.prepareStatement(
                        "DELETE FROM accounts " +
                                "WHERE account_id = ?");
                stm.setInt(1, selected.id);
                stm.executeUpdate();
                JOptionPane.showMessageDialog(null, "Employee deleted.");
                loadEmployees();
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