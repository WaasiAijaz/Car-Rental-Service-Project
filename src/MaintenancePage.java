import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.Date;

public class MaintenancePage extends JFrame {
    private JPanel panel;
    private JLabel carLabel;
    private JLabel maintenanceLabel;
    private JComboBox maintenanceCB;
    private JLabel descriptionLabel;
    private JTextArea descriptionTA;
    private JLabel costLabel;
    private JTextField costTF;
    private JLabel beginningLabel;
    private JLabel returnLabel;
    private JDateChooser JDateChooser1;
    private JDateChooser JDateChooser2;
    private JButton maintainVehicleButton;
    private JButton cancelButton;
    private final int accountId;
    private final int carId;
    public MaintenancePage(int accountId, int carId) {
        this.accountId = accountId;
        this.carId = carId;
        setContentPane(panel);
        setTitle("Maintenance Page");
        setBounds(600, 200, 650, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
        loadCarInfo();
        setUpButtons();
    }
    private void createUIComponents() {
        JDateChooser1 = new JDateChooser();
        JDateChooser2 = new JDateChooser();
    }
    private void loadCarInfo() {
        try {
            String query = "SELECT car_make, car_model, car_year " +
                    "FROM cars WHERE car_id = ?";
            PreparedStatement stm = Database.connection.prepareStatement(query);
            stm.setInt(1, carId);
            ResultSet rs = stm.executeQuery();
            if (rs.next()) {
                String make = rs.getString("car_make");
                String model = rs.getString("car_model");
                String year = rs.getString("car_year");
                carLabel.setText(make + " " + model + " (" + year + ")");
            } else {
                carLabel.setText("Car ID: " + carId);
            }
        } catch (Exception e) {
            carLabel.setText("Car ID: " + carId);
        }
    }
    private void setUpButtons() {
        maintainVehicleButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveMaintenance();
            }
        });
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new EmployeesPage(accountId);
                dispose();
            }
        });
    }

    private void saveMaintenance() {
        try {
            boolean maintenanceRequired = true;
            Object selected = maintenanceCB.getSelectedItem();
            if (selected != null && selected.toString().equalsIgnoreCase("false")) {
                maintenanceRequired = false;
            }
            String description = descriptionTA.getText().trim();
            String costText = costTF.getText().trim();
            Double cost = null;
            if (!costText.isEmpty()) {
                cost = Double.parseDouble(costText);
            }
            Date beginUtil = JDateChooser1.getDate();
            Date returnUtil = JDateChooser2.getDate();
            java.sql.Date beginSql = (beginUtil != null)
                    ? new java.sql.Date(beginUtil.getTime())
                    : null;
            java.sql.Date returnSql = (returnUtil != null)
                    ? new java.sql.Date(returnUtil.getTime())
                    : null;
            String query =
                    "INSERT INTO car_rental.maintenance " +
                            "(car_id, maintenance_required, maintenance_description, maintenance_cost, beginning_date, completed_date) " +
                            "VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement stm = Database.connection.prepareStatement(query);
            stm.setInt(1, carId);
            stm.setBoolean(2, maintenanceRequired);
            stm.setString(3, description);
            if (cost != null) {
                stm.setDouble(4, cost);
            } else {
                stm.setNull(4, Types.DOUBLE);
            }
            if (beginSql != null) {
                stm.setDate(5, beginSql);
            } else {
                stm.setNull(5, Types.DATE);
            }
            if (returnSql != null) {
                stm.setDate(6, returnSql);
            } else {
                stm.setNull(6, Types.DATE);
            }
            stm.executeUpdate();
            JOptionPane.showMessageDialog(this, "Maintenance saved successfully!");
            new EmployeesPage(accountId);
            dispose();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Invalid maintenance cost. Please enter a number.");
        } catch (Exception exc) {
            JOptionPane.showMessageDialog(this, "Error saving maintenance: " + exc.getMessage());
        }
    }
}