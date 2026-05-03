import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ViewCustomersPage extends JFrame {
    private JPanel panel;
    private JTable customerTable;
    private JScrollPane customerScrollPane;
    private JButton goBackButton;
    private final int accountId;

    public ViewCustomersPage(int accountId) {
        this.accountId = accountId;
        this.setContentPane(this.panel);
        this.setTitle("Customers and Rental History");
        this.setBounds(600, 200, 800, 400);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setVisible(true);
        loadCustomerHistory();
        setUpGoBackButton();
    }

    private void loadCustomerHistory() {
        try {
            String query =
                    "SELECT accounts.account_id, accounts.full_Name, accounts.email, " +
                            "reservations.reservation_id, cars.car_make, cars.car_model, " +
                            "reservations.beginning_date, reservations.returning_date, reservations.status " +
                            "FROM accounts " +
                            "LEFT JOIN reservations ON accounts.account_id = reservations.account_id " +
                            "LEFT JOIN cars ON reservations.car_id = cars.car_id " +
                            "WHERE accounts.role_id = 3 " +
                            "ORDER BY accounts.full_Name";
            PreparedStatement stm = Database.connection.prepareStatement(query);
            ResultSet rs = stm.executeQuery();
            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Customer ID");
            model.addColumn("Name");
            model.addColumn("Email");
            model.addColumn("Reservation ID");
            model.addColumn("Car");
            model.addColumn("Start Date");
            model.addColumn("End Date");
            model.addColumn("Status");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("account_id"),
                        rs.getString("full_Name"),
                        rs.getString("email"),
                        rs.getObject("reservation_id"),
                        rs.getString("car_make") + " " + rs.getString("car_model"),
                        rs.getString("beginning_date"),
                        rs.getString("returning_date"),
                        rs.getString("status")
                });
            }
            customerTable.setModel(model);
        } catch (Exception exc) {
            JOptionPane.showMessageDialog(this, exc.getMessage());
        }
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
