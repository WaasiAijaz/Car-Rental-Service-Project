import net.proteanit.sql.DbUtils;
import javax.swing.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class RentalHistory extends JFrame {
    private JPanel panel;
    private JTable table;
    private JButton goBackButton;
    private final int accountId;
    private final String fullName;

    public RentalHistory(int accountId, String fullName){
        this.accountId = accountId;
        this.fullName = fullName;
        this.setContentPane(this.panel);
        this.setTitle("Rental History");
        this.setBounds(600, 200, 700, 300);
        this.setVisible(true);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        populateTable();

        goBackButton.addActionListener(e -> {
            new CustomerWelcomePage(accountId, fullName);
            dispose();
        });
    }

    public void populateTable(){
        try {
            String query = "SELECT reservation_id, car_id, beginning_date, returning_date, long_term, status, coupon_id " +
                    "FROM car_rental.reservations " +
                    "WHERE account_id = " + accountId + " AND status = 'COMPLETED'";
            PreparedStatement stm = Database.connection.prepareStatement(query);
            ResultSet result = stm.executeQuery(query);

            if (!result.isBeforeFirst()) {
                JOptionPane.showMessageDialog(this, "You don't have any rental history yet!");
            }

            table.setModel(DbUtils.resultSetToTableModel(result));

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}


