import net.proteanit.sql.DbUtils;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ReservationsPage extends JFrame {
    private JPanel panel;
    private JTable table;
    private JButton goBackButton;
    private JButton cancelReservationButton;
    private final int accountId;
    private final String fullName;

    public ReservationsPage(int accountId, String fullName){
        this.accountId = accountId;
        this.fullName = fullName;
        this.setContentPane(this.panel);
        this.setTitle("Reservation Page");
        this.setBounds(600, 200, 700, 300);
        this.setVisible(true);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        populateTable();
        setUpCancelReservationsButton();
        setUpGoBackButton();
    }
    public void setUpGoBackButton(){
        goBackButton.addActionListener(e -> {
            new CustomerWelcomePage(accountId, fullName);
            dispose();
        });
    }
    public void setUpCancelReservationsButton() {
        cancelReservationButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = table.getSelectedRow();
                try {
                    int carId = Integer.parseInt(table.getValueAt(selectedRow, 1).toString());
                    int reservationId = Integer.parseInt(table.getValueAt(selectedRow, 0).toString());
                    String updateCarQuery = "UPDATE car_rental.cars " +
                            "SET availability_status = ? " +
                            "WHERE car_id = ?";
                    PreparedStatement carStmt = Database.connection.prepareStatement(updateCarQuery);
                    carStmt.setString(1, "AVAILABLE");
                    carStmt.setInt(2, carId);
                    carStmt.executeUpdate();
                    String updateResQuery = "UPDATE car_rental.reservations " +
                            "SET status = ? " +
                            "WHERE reservation_id = ?";
                    PreparedStatement resStmt = Database.connection.prepareStatement(updateResQuery);
                    resStmt.setString(1, "CANCELED");
                    resStmt.setInt(2, reservationId);
                    resStmt.executeUpdate();

                    JOptionPane.showMessageDialog(null, "Reservation Canceled!");
                    populateTable();

                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Unsuccessful cancellation!");
                }
            }
        });
    }

    public void populateTable(){
        try {
            String query = "SELECT reservation_id, car_id, beginning_date, returning_date, long_term, status, coupon_id " +
                    "FROM car_rental.reservations " +
                    "WHERE account_id = " + accountId + " AND status = 'ACTIVE'" ;
            PreparedStatement stm = Database.connection.prepareStatement(query);
            ResultSet result = stm.executeQuery(query);

            if (!result.isBeforeFirst()) {
                JOptionPane.showMessageDialog(this, "You don't have any active reservations at the moment.");
            }

            table.setModel(DbUtils.resultSetToTableModel(result));

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}


