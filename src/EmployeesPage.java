import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class EmployeesPage extends JFrame {
    private JPanel panel;
    private JLabel welcomeLabel;
    private JLabel optionsLabel;
    private JButton newVehicleButton;
    private JButton modifyVehicleButton;
    private JButton viewCustomersButton;
    private JButton specialRequestButton;
    private JButton manageVehiclesAvailabilityButton;
    private JButton createACouponCodeButton;
    private JButton backButton;
    private final int accountId;

    public EmployeesPage(int accountId) {
        this.accountId = accountId;
        this.setContentPane(panel);
        this.setTitle("Employee Welcome Page");
        this.setSize(600, 400);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setVisible(true);
        loadEmployeeName();
        setupOptionButtons();
        setUpBackButton();
    }

    public void loadEmployeeName() {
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
        newVehicleButton.addActionListener(e -> {
            new NewVehicle(accountId);
            dispose();
        });

        modifyVehicleButton.addActionListener(e -> {
            new ModifyVehicle(accountId);
            dispose();
        });

        viewCustomersButton.addActionListener(e -> {
            new ViewCustomersPage(accountId);
            dispose();
        });

        specialRequestButton.addActionListener(e ->{
                    new SpecialRequest(accountId);
                    dispose();
                }
        );

        manageVehiclesAvailabilityButton.addActionListener(e ->
                JOptionPane.showMessageDialog(this, "Access through modify vehicle page!")
        );

        createACouponCodeButton.addActionListener(e ->{
            new CouponPage(accountId);
            dispose();
                }
        );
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