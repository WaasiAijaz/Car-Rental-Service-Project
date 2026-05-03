import net.proteanit.sql.DbUtils;

import javax.swing.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AvailableCars extends JFrame {
    private JPanel panel;
    private JTable table;
    private JButton goBackButton;
    private JButton reserveCarButton;
    private final int accountId;
    private final String fullName;

    public AvailableCars(int accountId, String fullName) {
        this.accountId = accountId;
        this.fullName = fullName;
        this.setContentPane(this.panel);
        this.setTitle("Available Cars");
        this.setBounds(600, 200, 700, 400);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setVisible(true);
        populateTable();

        goBackButton.addActionListener(e -> {
            new CustomerWelcomePage(accountId, fullName);
            dispose();
        });
        reserveCarButton.addActionListener(e -> openReservationPageForSelectedCar());
    }
    private void populateTable() {
        try {
            String query = "SELECT car_id, car_make, car_model, car_year, car_color, car_type, rental_price " +
                    "FROM car_rental.cars " +
                    "WHERE availability_status = 'AVAILABLE'";
            PreparedStatement stm = Database.connection.prepareStatement(query);
            ResultSet result = stm.executeQuery();
            table.setModel(DbUtils.resultSetToTableModel(result));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading cars: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    private void openReservationPageForSelectedCar() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a car first.");
            return;
        }
        int carId = Integer.parseInt(table.getValueAt(selectedRow, 0).toString());
        String make = table.getValueAt(selectedRow, 1).toString();
        String model = table.getValueAt(selectedRow, 2).toString();
        int year = Integer.parseInt(table.getValueAt(selectedRow, 3).toString());
        String color = table.getValueAt(selectedRow, 4).toString();
        String type = table.getValueAt(selectedRow, 5).toString();
        double price = Double.parseDouble(table.getValueAt(selectedRow, 6).toString());
        String carInfo = year + " " + make + " " + model +
                " | Color: " + color +
                " | Type: " + type +
                " | Price per day: $" + price;
        new MakeReservationPage(accountId, fullName, carId, carInfo);
        dispose();
    }
}
