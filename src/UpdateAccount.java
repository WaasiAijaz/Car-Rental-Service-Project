import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;

public class UpdateAccount extends JFrame {
    private JPanel panel;
    private JTextField usernameTF;
    private JPasswordField passwordTF;
    private JTextField nameTF;
    private JTextField emailTF;
    private JTextField numberTF;
    private JButton updateButton;
    private JButton backButton;
    private JLabel usernameLabel;
    private JLabel passwordLabel;
    private JLabel nameLabel;
    private JLabel emailLabel;
    private JLabel numberLabel;
    private int accountID;
    private String fullName;

    public UpdateAccount(int accountID, String fullName) {
        this.accountID = accountID;
        this.fullName = fullName;
        this.setContentPane(this.panel);
        this.setTitle("Update Account Page");
        this.setBounds(600, 200, 300, 400);
        this.setVisible(true);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        backButton5();
        setUpUpdateButton();

    }
    public void setUpUpdateButton() {
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String query = "UPDATE accounts SET username = ?, password = ?, full_Name = ?, email = ?, phone_number = ? " +
                            "WHERE account_id = ?";
                    PreparedStatement stm = Database.connection.prepareStatement(query);
                    stm.setString(1, usernameTF.getText());
                    stm.setString(2, new String(passwordTF.getPassword()));
                    stm.setString(3, nameTF.getText());
                    stm.setString(4, emailTF.getText());
                    stm.setString(5, numberTF.getText());
                    stm.setInt(6, accountID);
                    stm.executeUpdate();
                    JOptionPane.showMessageDialog(null, "Account updated successfully!");
                } catch (Exception exc) {
                    JOptionPane.showMessageDialog(null, exc);
                    throw new RuntimeException(exc);
                }
            }
        });
    }
    public void backButton5(){
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new CustomerWelcomePage(accountID,fullName);
                dispose();
            }
        });
    }
}
