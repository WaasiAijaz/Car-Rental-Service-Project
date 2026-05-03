import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SignInPage extends JFrame {
    private JPanel panel;
    private JTextField userNameTF;
    private JPasswordField passwordTF;
    private JButton signInButton;
    private JButton signUpButton;
    private JButton cancelButton;
    private JLabel usernameLabel;
    private JLabel passwordLabel;
    private JLabel signInLabel;

    public SignInPage() {
        this.setContentPane(this.panel);
        this.setTitle("Sign In Page");
        this.setBounds(600, 200, 400, 400);
        this.setLocationRelativeTo(null);
        this.setVisible(true);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setupSignInButton();
        setUpSignUpButton();
        setUpCancelButton();
    }
    public void setupSignInButton() {
        signInButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String enteredUsername = userNameTF.getText();
                String enteredPassword = new String(passwordTF.getPassword());
                try {
                    String query = "SELECT * FROM accounts " +
                            "WHERE username = ?";
                    PreparedStatement stm = Database.connection.prepareStatement(query);
                    stm.setString(1, enteredUsername);
                    ResultSet result = stm.executeQuery();
                    result.first();
                    String passwordFromDB = result.getString("password");
                    int roleID = result.getInt("role_id");
                    int accountId = result.getInt("account_id");
                    String fullName = result.getString("full_Name");
                    boolean mustReset = result.getBoolean("password_reset");
                    if (enteredPassword.equals(passwordFromDB)) {
                        if (mustReset && (roleID == 2 || roleID == 3)) {
                            new PasswordResetPage(accountId, fullName, roleID);
                            dispose();
                            return;
                        }
                        if (roleID == 1) {
                            new AdminsPage(accountId);
                        } else if (roleID == 2) {
                            new EmployeesPage(accountId);
                        } else if (roleID == 3) {
                            new CustomerWelcomePage(accountId, fullName);
                        }
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(null, "Incorrect Credentials. Try Again.");
                    }
                } catch (Exception exc) {
                    JOptionPane.showMessageDialog(null, exc.getMessage());
                }
            }
        });
    }

    public void setUpSignUpButton() {
        signUpButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new CreateAccountPage();
                dispose();
            }
        });
    }

    public void setUpCancelButton() {
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                goBack();
            }
        });
    }

    public void goBack() {
        System.exit(0);
    }

    public static void main(String[] args) {
        Database.connect();
        new SignInPage();
    }
}