import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;

public class AdminManager {

    // Method to create a cashier account
    public static void createCashierAccount(JFrame mainFrame) {
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JTextField roleField = new JTextField("cashier");

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Role (default is cashier):"));
        panel.add(roleField);

        int result = JOptionPane.showConfirmDialog(mainFrame, panel, "Create Cashier Account", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String role = roleField.getText().trim();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "Both fields must be filled out!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Append the new cashier account to the "users.txt" file
            String newAccount = username + "," + role + "," + password;
            FileManager.appendDataToFile("users.txt", newAccount);

            JOptionPane.showMessageDialog(mainFrame, "Cashier account created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Method to remove a cashier account
    public static void removeCashierAccount(JFrame mainFrame) {
        // Read accounts from users.txt
        List<String[]> accounts = FileManager.readDataFromFile("users.txt");
        List<String> cashierAccounts = new ArrayList<>();

        // Filter out only cashier accounts (assuming cashier accounts have a specific role identifier in the file)
        for (String[] account : accounts) {
            if (account.length > 1 && account[1].equalsIgnoreCase("cashier")) { // Assuming column 1 is "Role"
                cashierAccounts.add(account[0]); // Assuming column 0 is "Username"
            }
        }

        // If no cashier accounts are found, show a message and exit
        if (cashierAccounts.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "No cashier accounts found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Convert cashier accounts list to an array
        String[] cashierArray = cashierAccounts.toArray(new String[0]);

        // Let the user select a cashier account to remove
        String selectedUsername = (String) JOptionPane.showInputDialog(
                mainFrame,
                "Select a cashier account to remove:",
                "Remove Cashier Account",
                JOptionPane.PLAIN_MESSAGE,
                null,
                cashierArray,
                null
        );

        // If the user cancels or doesn't select an account, exit
        if (selectedUsername == null || selectedUsername.trim().isEmpty()) {
            return;
        }

        // Remove the selected cashier account from the users.txt file
        boolean removed = removeAccountFromFile("users.txt", selectedUsername);

        // Notify the user of the result
        if (removed) {
            JOptionPane.showMessageDialog(mainFrame, "Cashier account removed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(mainFrame, "Failed to remove the cashier account. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    // Helper method to remove a specific user from the file
    private static boolean removeAccountFromFile(String fileName, String usernameToRemove) {
        try {
            // Read all accounts from the file
            List<String[]> accounts = FileManager.readDataFromFile(fileName);

            // Filter out the account with the matching username
            List<String[]> updatedAccounts = new ArrayList<>();
            boolean accountFound = false;
            for (String[] account : accounts) {
                if (!account[0].equals(usernameToRemove)) { // Assuming column 0 is "Username"
                    updatedAccounts.add(account);
                } else {
                    accountFound = true;
                }
            }

            // If the account was found and removed, write back the updated data
            if (accountFound) {
                FileManager.writeDataToFile(fileName, updatedAccounts);
                return true;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
