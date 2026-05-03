import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;

public class CouponPage extends JFrame {
    private JPanel panel;
    private JTextField codeTF;
    private JTextField descriptionTF;
    private JTextField amountTF;
    private JDateChooser JDateChooser1;
    private JButton createButton;
    private JButton cancelButton;
    private JLabel codeLabel;
    private JLabel descriptionLabel;
    private JLabel amountLabel;
    private JLabel expirationLabel;
    private int accountId;

    public CouponPage(int accountId) {
        this.accountId = accountId;
        this.setContentPane(this.panel);
        this.setTitle("Coupon Page");
        this.setBounds(600, 200, 400, 400);
        this.setLocationRelativeTo(null);
        this.setVisible(true);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUpCreateButton();
        setUpCancelButton();

    }
    public void setUpCreateButton(){
        createButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                String query = "INSERT INTO coupons (code, description, discount_percent, expiration_date)" +
                        " VALUES (?, ?, ?, ?)";
                PreparedStatement stm = Database.connection.prepareStatement(query);
                    java.util.Date utilDate = JDateChooser1.getDate();
                    if (utilDate == null) {
                        JOptionPane.showMessageDialog(null, "Please select an expiration date!");
                        return;
                    }
                    java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());
                stm.setString(1, codeTF.getText());
                stm.setString(2, descriptionTF.getText());
                int discount = Integer.parseInt(amountTF.getText());
                stm.setInt(3, discount);
                stm.setDate(4, sqlDate);
                stm.executeUpdate();
                JOptionPane.showMessageDialog(null, "New Coupon Created!");
            } catch (Exception exc) {
                JOptionPane.showMessageDialog(null, "Code Not Created. Try Again!");
                throw new RuntimeException(exc);
            }
            }
        });
    }
    public void setUpCancelButton(){
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new EmployeesPage(accountId);
                dispose();
            }
        });
    }
    public void createUIComponents() {
        JDateChooser1 = new JDateChooser();
    }
}
