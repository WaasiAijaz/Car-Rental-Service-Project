import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;

public class PasswordResetPage extends JFrame {
    private JPanel panel;
    private JPasswordField newpasswordTF;
    private JPasswordField confirmpasswordTF;
    private JButton ConfirmButton;
    private JButton cancelButton;
    private JLabel newpasswordLabel;
    private JLabel confirmpasswordLabel;
    private final int accountId;
    private final String fullName;
    private final int roleId;

    public PasswordResetPage(int accountId, String fullName, int roleId) {
        this.accountId = accountId;
        this.fullName = fullName;
        this.roleId = roleId;
        this.setContentPane(panel);
        this.setTitle("Reset Password");
        this.setSize(400, 250);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setVisible(true);
        setUpSaveButton();
        setUpCancelButton();
    }

    private void setUpSaveButton() {
        ConfirmButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String newPassword = new String(newpasswordTF.getPassword());
                String confirmPassword = new String(confirmpasswordTF.getPassword());

                if (!newPassword.equals(confirmPassword)) {
                    JOptionPane.showMessageDialog(PasswordResetPage.this, "Passwords do not match.");
                    return;
                }

                try {
                    String query = "UPDATE accounts SET password = ?, password_reset = FALSE " +
                            "WHERE account_id = ?";
                    PreparedStatement stm = Database.connection.prepareStatement(query);
                    stm.setString(1, newPassword);
                    stm.setInt(2, accountId);
                    stm.executeUpdate();

                    JOptionPane.showMessageDialog(PasswordResetPage.this, "Password updated successfully!");

                    if (roleId == 2) {
                        new EmployeesPage(accountId);
                    } else if (roleId == 3) {
                        new CustomerWelcomePage(accountId, fullName);
                    } else {
                        new SignInPage();
                    }

                    dispose();

                } catch (Exception exc) {
                    JOptionPane.showMessageDialog(PasswordResetPage.this, exc.getMessage());
                }
            }
        });
    }

    private void setUpCancelButton() {
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new SignInPage();
                dispose();
            }
        });
    }
}
