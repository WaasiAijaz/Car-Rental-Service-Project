import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;

public class CreateAccountPage extends JFrame{
    private JPanel panel;
    private JTextField userNameTF;
    private JPasswordField passwordTF;
    private JTextField nameTF;
    private JTextField emailTF;
    private JButton createAccountButton;
    private JLabel usernameLabel;
    private JLabel passwordLabel;
    private JLabel nameLabel;
    private JLabel emailLabel;
    private JTextField numberTF;
    private JLabel numberLabel;
    private JButton goBackButton;

    public CreateAccountPage(){
        this.setContentPane(this.panel);
        this.setTitle("Create Account Page");
        this.setBounds(600, 200, 300, 400);
        this.setVisible(true);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUpCreateAccountButton();
        setUpGoBackButton();

    }
    public void setUpCreateAccountButton(){
        createAccountButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String query = "INSERT INTO accounts (username, password, full_Name, email, phone_number)" +
                            " VALUES (?, ?, ?, ?, ?)";
                    PreparedStatement stm = Database.connection.prepareStatement(query);

                    stm.setString(1, userNameTF.getText());
                    stm.setString(2, new String (passwordTF.getPassword()));
                    stm.setString(3, nameTF.getText());
                    stm.setString(4, emailTF.getText());
                    stm.setString(5, numberTF.getText());
                    stm.executeUpdate();
                    JOptionPane.showMessageDialog(null, "The new customer was added to the database!");
                } catch (Exception exc) {
                    JOptionPane.showMessageDialog(null, exc);
                    throw new RuntimeException(exc);
                }
            }
        });
    }
    private void setUpGoBackButton() {
        goBackButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new SignInPage();
                dispose();
            }
        });
    }
}
