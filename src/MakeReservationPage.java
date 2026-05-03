import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MakeReservationPage extends JFrame {
    private JPanel panel;
    private JLabel carInfoLabel;
    private JCheckBox longTermCheckBox;
    private JTextField couponCodeTF;
    private JButton reserveCarButton;
    private JButton goBackButton;
    private JLabel beginningLabel;
    private JLabel returningLabel;
    private JDateChooser beginDateChooser;
    private JDateChooser returnDateChooser;
    private JComboBox<String> beginTimeCB;
    private JComboBox<String> returnTimeCB;
    private JLabel longTermLabel;
    private JLabel couponCodeLabel;
    private int accountId;
    private String fullName;
    private int carId;

    public MakeReservationPage(int accountId, String fullName, int carId, String carInfoText) {
        this.accountId = accountId;
        this.fullName = fullName;
        this.carId = carId;
        setContentPane(panel);
        setTitle("Make Reservation Page");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        carInfoLabel.setText(carInfoText);
        goBackButton.addActionListener(e -> {
            new AvailableCars(accountId, fullName);
            dispose();
        });
        reserveCarButton.addActionListener(e -> reserveCar());
        setVisible(true);
    }
    private void createUIComponents() {
        beginDateChooser = new JDateChooser();
        returnDateChooser = new JDateChooser();
    }
    private void reserveCar() {
        try {
            Date beginDate = beginDateChooser.getDate();
            Date returnDate = returnDateChooser.getDate();
            if (beginDate == null || returnDate == null) {
                JOptionPane.showMessageDialog(this, "Please select both beginning and returning dates.");
                return;
            }
            if (!returnDate.after(beginDate)) {
                JOptionPane.showMessageDialog(this, "Returning date must be after beginning date.");
                return;
            }
            String beginTime = (String) beginTimeCB.getSelectedItem();
            String returnTime = (String) returnTimeCB.getSelectedItem();
            if (beginTime == null || returnTime == null) {
                JOptionPane.showMessageDialog(this, "Please select times for both dates.");
                return;
            }
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            String beginDateStr = dateFormat.format(beginDate);
            String returnDateStr = dateFormat.format(returnDate);
            String beginDateTime = beginDateStr + " " + beginTime + ":00";
            String returnDateTime = returnDateStr + " " + returnTime + ":00";
            boolean longTerm = longTermCheckBox.isSelected();
            String couponCode = couponCodeTF.getText().trim();
            Integer couponId = null;
            if (!couponCode.isEmpty()) {
                String couponQuery = "SELECT coupon_id " +
                        "FROM car_rental.coupons " +
                        "WHERE code = ?";
                PreparedStatement couponStm = Database.connection.prepareStatement(couponQuery);
                couponStm.setString(1, couponCode);
                ResultSet couponRs = couponStm.executeQuery();
                if (couponRs.next()) {
                    couponId = couponRs.getInt("coupon_id");
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Coupon code not found. It will be ignored.");
                }
            }
            String insertQuery =
                    "INSERT INTO car_rental.reservations " +
                            "(account_id, car_id, beginning_date, returning_date, long_term, status, coupon_id) " +
                            "VALUES (?, ?, ?, ?, ?, 'ACTIVE', ?)";
            PreparedStatement insertStm = Database.connection.prepareStatement(insertQuery);
            insertStm.setInt(1, accountId);
            insertStm.setInt(2, carId);
            insertStm.setString(3, beginDateTime);
            insertStm.setString(4, returnDateTime);
            insertStm.setBoolean(5, longTerm);

            if (couponId == null) {
                insertStm.setNull(6, java.sql.Types.INTEGER);
            } else {
                insertStm.setInt(6, couponId);
            }
            insertStm.executeUpdate();
            String updateCarQuery =
                    "UPDATE car_rental.cars S" +
                            "ET availability_status = 'RESERVED' " +
                            "WHERE car_id = ?";
            PreparedStatement updateStm = Database.connection.prepareStatement(updateCarQuery);
            updateStm.setInt(1, carId);
            updateStm.executeUpdate();
            JOptionPane.showMessageDialog(this, "Reservation created successfully!");
            new CustomerWelcomePage(accountId, fullName);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error creating reservation: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
