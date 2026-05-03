import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DeleteAccountPage extends JFrame {
    private JPanel panel;
    private JTable accountsTable;
    private JButton deleteButton;
    private JButton cancelButton;
    private JLabel deleteLabel;
    private final int accountId;

    public DeleteAccountPage(int accountId) {
        this.accountId = accountId;
        this.setContentPane(panel);
        this.setTitle("Delete Accounts");
        this.setSize(700, 400);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setVisible(true);
        loadAccounts();
        setUpDeleteButton();
        setUpCancelButton();
    }

    private void loadAccounts() {
        try {
            String query =
                    "SELECT account_id, full_Name, email, role_id " +
                            "FROM accounts " +
                            "WHERE role_id = 2 OR role_id = 3 " +
                            "ORDER BY role_id, full_Name";
            PreparedStatement stm = Database.connection.prepareStatement(query);
            ResultSet rs = stm.executeQuery();
            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Account ID");
            model.addColumn("Name");
            model.addColumn("Email");
            model.addColumn("Role");
            while (rs.next()) {
                int id = rs.getInt("account_id");
                String name = rs.getString("full_Name");
                String email = rs.getString("email");
                int role = rs.getInt("role_id");
                String roleText = (role == 2) ? "EMPLOYEE" : "CUSTOMER";
                model.addRow(new Object[]{id, name, email, roleText});
            }
            accountsTable.setModel(model);
        } catch (Exception exc) {
            JOptionPane.showMessageDialog(this, exc.getMessage());
        }
    }
    private void setUpDeleteButton() {
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = accountsTable.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(DeleteAccountPage.this,
                            "Please select an account to delete.");
                    return;
                }
                int selectedAccountId = (int) accountsTable.getValueAt(selectedRow, 0);
                try {
                    String deleteQuery = "DELETE FROM accounts " +
                            "WHERE account_id = ?";
                    PreparedStatement deleteStm = Database.connection.prepareStatement(deleteQuery);
                    deleteStm.setInt(1, selectedAccountId);
                    deleteStm.executeUpdate();

                    JOptionPane.showMessageDialog(DeleteAccountPage.this,
                            "Account deleted successfully.");
                    loadAccounts();
                } catch (Exception exc) {
                    JOptionPane.showMessageDialog(DeleteAccountPage.this, exc.getMessage());
                }
            }
        });
    }

    private void setUpCancelButton() {
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AdminsPage(accountId);
                dispose();
            }
        });
    }
}
