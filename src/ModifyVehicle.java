import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ModifyVehicle extends JFrame {
    private JPanel panel;
    private JButton updateVehicleButton;
    private JTextField makeTF;
    private JTextField modelTF;
    private JTextField priceTF;
    private JButton goBackButton;
    private JLabel makeLabel;
    private JLabel modelLabel;
    private JLabel yearLabel;
    private JLabel colorLabel;
    private JLabel typeLabel;
    private JLabel statusLabel;
    private JLabel priceLabel;
    private JComboBox vehicleCB;
    private JComboBox yearCB;
    private JComboBox typeCB;
    private JComboBox statusCB;
    private JComboBox colorCB;
    private final int accountId;

    public ModifyVehicle(int accountId) {
        this.accountId = accountId;
        this.setContentPane(this.panel);
        this.setTitle("Modify Vehicle Page");
        this.setBounds(600, 200, 600, 400);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setVisible(true);

        loadVehiclesIntoComboBox();
        setUpVehicleComboBox();
        setUpCreateAccountButton();
        setUpGoBackButton();
    }

    private void loadVehiclesIntoComboBox() {
        try {
            String query = "SELECT car_id, car_make, car_model, car_year " +
                    "FROM cars";
            PreparedStatement stm = Database.connection.prepareStatement(query);
            ResultSet rs = stm.executeQuery();

            vehicleCB.removeAllItems();
            while (rs.next()) {
                int id = rs.getInt("car_id");
                String make = rs.getString("car_make");
                String model = rs.getString("car_model");
                String year = rs.getString("car_year");
                String label = id + " - " + make + " " + model + " (" + year + ")";
                vehicleCB.addItem(new VehicleItem(id, label));
            }
            if (vehicleCB.getItemCount() > 0) {
                VehicleItem firstItem = (VehicleItem) vehicleCB.getItemAt(0);
                loadVehicleDetails(firstItem.id);
            }
        } catch (Exception exc) {
            JOptionPane.showMessageDialog(this, exc.getMessage());
        }
    }

    private void setUpVehicleComboBox() {
        vehicleCB.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                VehicleItem item = (VehicleItem) vehicleCB.getSelectedItem();
                if (item != null) {
                    loadVehicleDetails(item.id);
                }
            }
        });
    }

    private void loadVehicleDetails(int carId) {
        try {
            String query = "SELECT car_make, car_model, car_year, car_color, car_type, " +
                    "availability_status, rental_price " +
                    "FROM cars " +
                    "WHERE car_id = ?";
            PreparedStatement stm = Database.connection.prepareStatement(query);
            stm.setInt(1, carId);
            ResultSet rs = stm.executeQuery();

            if (rs.next()) {
                makeTF.setText(rs.getString("car_make"));
                modelTF.setText(rs.getString("car_model"));
                yearCB.setSelectedItem(rs.getString("car_year"));
                colorCB.setSelectedItem(rs.getString("car_color"));
                typeCB.setSelectedItem(rs.getString("car_type"));
                statusCB.setSelectedItem(rs.getString("availability_status"));
                priceTF.setText(rs.getString("rental_price"));
            }
        } catch (Exception exc) {
            JOptionPane.showMessageDialog(this, exc.getMessage());
        }
    }
    public void setUpCreateAccountButton() {
        updateVehicleButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    VehicleItem item = (VehicleItem) vehicleCB.getSelectedItem();
                    if (item == null) {
                        JOptionPane.showMessageDialog(null, "Please select a vehicle first.");
                        return;
                    }
                    int carId = item.id;
                    String newStatus = statusCB.getSelectedItem().toString();
                    String query = "UPDATE cars " +
                            "SET car_make = ?, car_model = ?, car_year = ?, car_color = ?, " +
                            "car_type = ?, availability_status = ?, rental_price = ? " +
                            "WHERE car_id = ?";
                    PreparedStatement stm = Database.connection.prepareStatement(query);
                    stm.setString(1, makeTF.getText());
                    stm.setString(2, modelTF.getText());
                    stm.setString(3, yearCB.getSelectedItem().toString());
                    stm.setString(4, colorCB.getSelectedItem().toString());
                    stm.setString(5, typeCB.getSelectedItem().toString());
                    stm.setString(6, newStatus);
                    stm.setString(7, priceTF.getText());
                    stm.setInt(8, carId);
                    stm.executeUpdate();
                    JOptionPane.showMessageDialog(null, "Vehicle updated successfully!");
                    if (newStatus.equalsIgnoreCase("Maintenance")) {
                        new MaintenancePage(accountId, carId);
                        dispose();
                    }
                } catch (Exception exc) {
                    JOptionPane.showMessageDialog(null, exc.getMessage());
                    throw new RuntimeException(exc);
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

    private static class VehicleItem {
        int id;
        String label;

        VehicleItem(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}