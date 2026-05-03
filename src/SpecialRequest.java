import net.proteanit.sql.DbUtils;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SpecialRequest extends JFrame {
    private JPanel panel;
    private JTable requestsTable;
    private JButton confirmButton;
    private JButton denyButton;
    private JButton cancelButton;
    private JScrollPane requestsSP;
    private int accountId;

    public SpecialRequest(int accountId) {
        this.accountId = accountId;
        this.setContentPane(panel);
        this.setTitle("Special Request Page");
        this.setSize(600, 400);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setVisible(true);
        setUpApproveButton();
        setUpDenyButton();
        setUpBackButton();
        populateTable();
    }
    public void populateTable() {
        try {
            String query =
                    "SELECT reservations.reservation_id, " +
                            "reservations.account_id, " +
                            "reservations.car_id, " +
                            "reservations.beginning_date, " +
                            "reservations.returning_date, " +
                            "reservations.long_term " +
                            "FROM car_rental.reservations " +
                            "INNER JOIN car_rental.accounts " +
                            "ON reservations.account_id = accounts.account_id " +
                            "INNER JOIN car_rental.user_roles " +
                            "ON accounts.role_id = user_roles.role_id " +
                            "INNER JOIN car_rental.cars " +
                            "ON reservations.car_id = cars.car_id " +
                            "WHERE reservations.long_term = TRUE";
            PreparedStatement stm = Database.connection.prepareStatement(query);
            ResultSet result = stm.executeQuery();
            requestsTable.setModel(DbUtils.resultSetToTableModel(result));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error loading special requests.");
        }
    }
    public void setUpApproveButton() {
        confirmButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = requestsTable.getSelectedRow();
                try {
                    int carId = Integer.parseInt(requestsTable.getValueAt(selectedRow, 2).toString());

                    String query = "UPDATE car_rental.cars " +
                            "SET availability_status = ? " +
                            "WHERE car_id = ?";
                    PreparedStatement stm = Database.connection.prepareStatement(query);
                    stm.setString(1, "ACTIVE");
                    stm.setInt(2, carId);
                    int rows = stm.executeUpdate();
                    if (rows > 0) {
                        JOptionPane.showMessageDialog(null, "The car is now reserved!");
                        populateTable();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Reservation approval failed.");
                }
            }
        });
    }
    public void setUpDenyButton() {
        denyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = requestsTable.getSelectedRow();
                try {
                    int reservationId = Integer.parseInt(requestsTable.getValueAt(selectedRow, 0).toString());
                    int carId = Integer.parseInt(requestsTable.getValueAt(selectedRow, 2).toString());
                    String deleteQuery = "DELETE FROM car_rental.reservations " +
                            "WHERE reservation_id = ?";
                    PreparedStatement deleteStmt = Database.connection.prepareStatement(deleteQuery);
                    deleteStmt.setInt(1, reservationId);
                    int deletedRows = deleteStmt.executeUpdate();
                    String updateQuery = "UPDATE car_rental.cars " +
                            "SET availability_status = ?" +
                            " WHERE car_id = ?";
                    PreparedStatement updateStmt = Database.connection.prepareStatement(updateQuery);
                    updateStmt.setString(1, "AVAILABLE");
                    updateStmt.setInt(2, carId);
                    updateStmt.executeUpdate();
                    if (deletedRows > 0) {
                        JOptionPane.showMessageDialog(null, "Request Denied!");
                        populateTable();
                    } else {
                        JOptionPane.showMessageDialog(null, "No reservation was removed.");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Failed to deny request.");
                }
            }
        });
    }
    public void setUpBackButton() {
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new EmployeesPage(accountId);
                dispose();
            }
        });
    }
}