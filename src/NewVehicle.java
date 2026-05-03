import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;

public class NewVehicle extends JFrame {
    private JPanel panel;
    private JLabel makeLabel;
    private JLabel modelLabel;
    private JLabel yearLabel;
    private JLabel colorLabel;
    private JLabel typeLabel;
    private JLabel statusLabel;
    private JLabel priceLabel;
    private JTextField modelTF;
    private JTextField priceTF;
    private JComboBox statusCB;
    private JComboBox typeCB;
    private JComboBox makeCB;
    private JComboBox yearCB;
    private JComboBox comboBox3;
    private JButton addNewVehicleButton;
    private JButton goBackButton;
    private final int accountId;

    public NewVehicle(int accountId) {
        this.accountId = accountId;
        this.setContentPane(this.panel);
        this.setTitle("New Vehicle Page");
        this.setBounds(600, 200, 400, 350);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setVisible(true);
        setUpAddNewVehicleButton();
        setUpGoBackButton();
    }

    private void setUpAddNewVehicleButton() {
        addNewVehicleButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String query = "INSERT INTO cars " +
                            "(car_make, car_model, car_year, car_color, car_type, availability_status, rental_price) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?)";
                    PreparedStatement stm = Database.connection.prepareStatement(query);
                    String make = makeCB.getSelectedItem().toString();
                    String model = modelTF.getText().trim();
                    int year = Integer.parseInt(yearCB.getSelectedItem().toString());
                    String color = comboBox3.getSelectedItem().toString();
                    String type = typeCB.getSelectedItem().toString();
                    String status = statusCB.getSelectedItem().toString();
                    double price = Double.parseDouble(priceTF.getText().trim());
                    stm.setString(1, make);
                    stm.setString(2, model);
                    stm.setInt(3, year);
                    stm.setString(4, color);
                    stm.setString(5, type);
                    stm.setString(6, status);
                    stm.setDouble(7, price);
                    stm.executeUpdate();

                    JOptionPane.showMessageDialog(
                            NewVehicle.this,
                            "The new car was added to the database!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } catch (Exception exc) {
                    JOptionPane.showMessageDialog(
                            NewVehicle.this,
                            "Error adding vehicle: " + exc.getMessage(),
                            "Database Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });
    }

    private void setUpGoBackButton() {
        goBackButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new EmployeesPage(accountId);
                dispose();
            }
        });
    }
}
