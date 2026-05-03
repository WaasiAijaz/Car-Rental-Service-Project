import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CustomerWelcomePage extends JFrame {
    private JPanel panel;
    private JLabel welcomeLabel;
    private JLabel optionsLabel;
    private JButton availableCarsButton;
    private JButton reservationsButton;
    private JButton rentalHistoryButton;
    private JButton accountInformationButton;
    private JButton updateProfileButton;
    private JButton backButton;
    private final int accountId;
    private final String fullName;

    public CustomerWelcomePage(int accountId,String fullName ) {
        this.accountId= accountId;
        this.fullName= fullName;
        this.setContentPane(panel);
        this.setTitle("Customer Welcome Page");
        this.setSize(600, 400);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        welcomeLabel.setText("Welcome, " + fullName + "!");
        this.setVisible(true);
        setUpBackButton();
        setupOptionButtons();
    }
    private void setupOptionButtons() {
        availableCarsButton.addActionListener(e -> {
            new AvailableCars(accountId, fullName);
            dispose();
        });

        reservationsButton.addActionListener(e -> {
           new ReservationsPage(accountId, fullName);
           dispose();
        });

        rentalHistoryButton.addActionListener(e -> {
            new RentalHistory(accountId, fullName);
            dispose();
        });

        accountInformationButton.addActionListener(e -> {
            new AccountInformation(accountId, fullName);
            dispose();
        });

        updateProfileButton.addActionListener(e -> {
            new UpdateAccount(accountId,fullName);
            dispose();
        });
    }
    public void setUpBackButton(){
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new SignInPage();
                dispose();
            }
        });
    }
}