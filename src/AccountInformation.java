import net.proteanit.sql.DbUtils;
import javax.swing.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AccountInformation extends JFrame {
    private JPanel panel;
    private JTable table;
    private JButton goBackButton;
    private final int accountId;
    private final String fullName;

    public AccountInformation(int accountId, String fullName){
        this.accountId = accountId;
        this.fullName = fullName;
        this.setContentPane(this.panel);
        this.setTitle("Account Information");
        this.setBounds(600, 200, 700, 300);
        this.setVisible(true);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        populateTable();

        goBackButton.addActionListener(e -> {
            new CustomerWelcomePage(accountId,fullName);
            dispose();
        });
    }

    public void populateTable(){
        try {
            String query = "SELECT accounts.username, accounts.password, accounts.full_Name, accounts.email, accounts.phone_number, user_roles.role_name " +
                    "FROM car_rental.accounts " +
                    "INNER JOIN car_rental.user_roles ON accounts.role_id = user_roles.role_id " +
                    "WHERE accounts.account_id = " + accountId;
            PreparedStatement stm = Database.connection.prepareStatement(query);
            ResultSet result = stm.executeQuery(query);
            table.setModel(DbUtils.resultSetToTableModel(result));

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}