import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class RemoveVehicle extends JFrame {
    private JPanel panel;
    private JComboBox vehicleCB;
    private JLabel makeLabel;
    private JLabel modelLabel;
    private JLabel yearLabel;
    private JLabel colorLabel;
    private JLabel typeLabel;
    private JLabel statusLabel;
    private JLabel priceLabel;
    private JTextField makeTF;
    private JTextField modelTF;
    private JComboBox yearCB;
    private JComboBox colorCB;
    private JComboBox typeCB;
    private JComboBox statusCB;
    private JTextField priceTF;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton cancelButton;
    private final int accountId;

    public RemoveVehicle(int accountId) {
        this.accountId = accountId;
        setContentPane(panel);
        setTitle("Modify Vehicle Page");
        setBounds(600, 200, 600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
        loadVehicles();
        setupActions();
    }
    private void loadVehicles() {
        try {
            String query = "SELECT car_id, car_make, car_model, car_year " +
                    "FROM cars";
            PreparedStatement stm = Database.connection.prepareStatement(query);
            ResultSet result = stm.executeQuery();
            vehicleCB.removeAllItems();
            while (result.next()) {
                int carId = result.getInt("car_id");
                String make = result.getString("car_make");
                String model = result.getString("car_model");
                String year = result.getString("car_year");
                String label = carId + " - " + make + " " + model + " (" + year + ")";
                vehicleCB.addItem(new VehicleItem(carId, label));
            }
            if (vehicleCB.getItemCount() > 0) {
                VehicleItem first = (VehicleItem) vehicleCB.getItemAt(0);
                loadVehicleDetails(first.id);
            }
        } catch (Exception exc) {
            JOptionPane.showMessageDialog(this, exc.getMessage());
        }
    }
    private void loadVehicleDetails(int carId) {
        try {
            String query = "SELECT car_make, car_model, car_year, car_color, car_type, " +
                    "availability_status, rental_price " +
                    "FROM cars " +
                    "WHERE car_id = ?";
            PreparedStatement stm = Database.connection.prepareStatement(query);
            stm.setInt(1, carId);
            ResultSet result = stm.executeQuery();
            if (result.next()) {
                String make = result.getString("car_make");
                String model = result.getString("car_model");
                String year = result.getString("car_year");
                String color = result.getString("car_color");
                String type = result.getString("car_type");
                String status = result.getString("availability_status");
                String price = result.getString("rental_price");
                makeTF.setText(make == null ? "" : make);
                modelTF.setText(model == null ? "" : model);
                priceTF.setText(price == null ? "" : price);
                yearCB.setSelectedItem(year);
                colorCB.setSelectedItem(color);
                typeCB.setSelectedItem(type);
                statusCB.setSelectedItem(status);
            }
        } catch (Exception exc) {
            JOptionPane.showMessageDialog(this, exc.getMessage());
        }
    }
    private void setupActions() {
        vehicleCB.addActionListener(e ->
                loadVehicleDetails(((VehicleItem) vehicleCB.getSelectedItem()).id)
        );
        updateButton.addActionListener(e -> {
            try {
                VehicleItem selected = (VehicleItem) vehicleCB.getSelectedItem();
                String make = makeTF.getText();
                String model = modelTF.getText();
                String year = yearCB.getSelectedItem().toString();
                String color = colorCB.getSelectedItem().toString();
                String type = typeCB.getSelectedItem().toString();
                String status = statusCB.getSelectedItem().toString();
                String price = priceTF.getText();
                String query = "UPDATE cars SET car_make = ?, car_model = ?, car_year = ?, " +
                        "car_color = ?, car_type = ?, availability_status = ?, " +
                        "rental_price = ? " +
                        "WHERE car_id = ?";
                PreparedStatement stm = Database.connection.prepareStatement(query);
                stm.setString(1, make);
                stm.setString(2, model);
                stm.setString(3, year);
                stm.setString(4, color);
                stm.setString(5, type);
                stm.setString(6, status);
                stm.setString(7, price);
                stm.setInt(8, selected.id);
                stm.executeUpdate();
                JOptionPane.showMessageDialog(null, "Vehicle updated.");
            } catch (Exception exc) {
                JOptionPane.showMessageDialog(null, exc.getMessage());
            }
        });
        deleteButton.addActionListener(e -> {
            try {
                VehicleItem selected = (VehicleItem) vehicleCB.getSelectedItem();
                String query = "DELETE FROM cars " +
                        "WHERE car_id = ?";
                PreparedStatement stm = Database.connection.prepareStatement(query);
                stm.setInt(1, selected.id);
                stm.executeUpdate();
                JOptionPane.showMessageDialog(null, "Vehicle deleted.");
                loadVehicles();
            } catch (Exception exc) {
                JOptionPane.showMessageDialog(null, exc.getMessage());
            }
        });
        cancelButton.addActionListener(e -> {
            new AdminsPage(accountId);
            dispose();
        });
    }
    private static class VehicleItem {
        int id;
        String label;
        VehicleItem(int id, String label) { this.id = id; this.label = label; }
        public String toString() { return label; }
    }
}