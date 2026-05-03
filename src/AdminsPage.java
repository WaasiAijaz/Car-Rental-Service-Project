import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class AdminsPage extends JFrame {
    private JPanel panel;
    private JButton createEmployeeButton;
    private JButton deleteCustomerButton;
    private JButton modifyEmployeeButton;
    private JButton modifyCustomerButton;
    private JButton modifyVehicleButton;
    private JLabel welcomeLabel;
    private JLabel optionsLabel;
    private JButton backButton;
    private final int accountId;

    public AdminsPage(int accountId) {
        this.accountId = accountId;
        this.setContentPane(panel);
        this.setTitle("Admin Welcome Page");
        this.setSize(600, 400);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setVisible(true);
        loadAdminName();
        setupOptionButtons();
        setUpBackButton();
    }

    public void loadAdminName() {
        try {
            String query = "SELECT full_Name " +
                    "FROM accounts " +
                    "WHERE account_id = ?";
            PreparedStatement stm = Database.connection.prepareStatement(query);
            stm.setInt(1, accountId);
            ResultSet result = stm.executeQuery();

            if (result.next()) {
                String name = result.getString("full_Name");
                if (name == null) name = "";
                welcomeLabel.setText("Welcome, " + name);
            }

        } catch (Exception exc) {
            JOptionPane.showMessageDialog(this, exc.getMessage());
        }
    }

    public void setupOptionButtons() {
        createEmployeeButton.addActionListener(e -> {
            new NewEmployeePage(accountId);
            dispose();
        });

        deleteCustomerButton.addActionListener(e -> {
            new DeleteAccountPage(accountId);
            dispose();
        });

        modifyEmployeeButton.addActionListener(e -> {
            new ModifyEmployeePage(accountId);
            dispose();
        });

        modifyCustomerButton.addActionListener(e -> {
            new ModifyCustomersPage(accountId);
            dispose();
        });

        modifyVehicleButton.addActionListener(e -> {
            new RemoveVehicle(accountId);
            dispose();
        });
    }
    public void setUpBackButton(){
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new SignInPage();
                dispose();
            }
        });
    }
}