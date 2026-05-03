import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;

public class NewEmployeePage extends JFrame {
    private JPanel panel;
    private JTextField usernameTF;
    private JPasswordField passwordTF;
    private JTextField fullNameTF;
    private JButton createAccountButton;
    private JButton cancelButton;
    private JLabel usernameLabel;
    private JLabel passwordLabel;
    private JLabel fullNameLabel;
    private final int accountId;

    public NewEmployeePage(int accountId) {
        this.accountId = accountId;
        this.setContentPane(panel);
        this.setTitle("New Employee Account");
        this.setSize(400, 250);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setVisible(true);
        setUpCreateAccountButton();
        setUpCancelButton();
    }

    private void setUpCreateAccountButton() {
        createAccountButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameTF.getText();
                String password = new String(passwordTF.getPassword());
                String fullName = fullNameTF.getText();
                try {
                    String query =
                            "INSERT INTO accounts " +
                                    "(username, password, full_Name, role_id, password_reset) " +
                                    "VALUES (?, ?, ?, 2, TRUE)";
                    PreparedStatement stm = Database.connection.prepareStatement(query);
                    stm.setString(1, username);
                    stm.setString(2, password);
                    stm.setString(3, fullName);
                    stm.executeUpdate();
                    JOptionPane.showMessageDialog(
                            NewEmployeePage.this,
                            "Employee account created successfully!"
                    );
                    usernameTF.setText("");
                    passwordTF.setText("");
                    fullNameTF.setText("");

                } catch (Exception exc) {
                    JOptionPane.showMessageDialog(
                            NewEmployeePage.this,
                            exc.getMessage()
                    );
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