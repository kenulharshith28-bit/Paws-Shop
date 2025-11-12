import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class PawsShopApp {
    private static JFrame mainFrame = new JFrame("Paws Shop System");
    private static String currentRole;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PawsShopApp::createLoginPage);
    }

    public static void setRole(String role) {
        currentRole = role;
        showMainMenu();
    }

    // Helper method to create a panel with a background image
    private static JPanel createBackgroundPanel(String imagePath) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon icon = new ImageIcon(imagePath);
                Image image = icon.getImage();
                g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
            }
        };
        panel.setLayout(new BorderLayout());
        return panel;
    }

    private static void createLoginPage() {
        mainFrame.setTitle("Login - Paws Shop System");
        mainFrame.setSize(400, 350);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setResizable(false);

        // Background Panel
        String backgroundImagePath = "R (2).jpeg"; // Update with correct path
        JPanel backgroundPanel = createBackgroundPanel(backgroundImagePath);

        // Login Panel
        JPanel loginPanel = new JPanel();
        loginPanel.setOpaque(false); // Transparent panel
        loginPanel.setLayout(new GridBagLayout()); // Use GridBagLayout for precise alignment
        loginPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); // Padding for spacing

        // Components
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 14)); // Bold, larger font
        usernameLabel.setForeground(Color.WHITE); // Highlight text

        JTextField usernameField = new JTextField();
        usernameField.setPreferredSize(new Dimension(200, 30)); // Fixed size

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 14)); // Bold, larger font
        passwordLabel.setForeground(Color.WHITE); // Highlight text

        JPasswordField passwordField = new JPasswordField();
        passwordField.setPreferredSize(new Dimension(200, 30)); // Fixed size

        JButton loginButton = new JButton("Login");
        loginButton.setPreferredSize(new Dimension(100, 30)); // Standard button size

        // Layout Constraints
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); // Spacing between components
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        loginPanel.add(usernameLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        loginPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        loginPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        loginPanel.add(passwordField, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        loginPanel.add(loginButton, gbc);

        // Add action listener for the login button
        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();

            String role = authenticate(username, password);
            if (role != null) {
                JOptionPane.showMessageDialog(mainFrame, "Login Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                setRole(role);
            } else {
                JOptionPane.showMessageDialog(mainFrame, "Invalid Username or Password!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Combine background and login panel
        backgroundPanel.add(loginPanel, BorderLayout.CENTER);

        mainFrame.setContentPane(backgroundPanel);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }

    private static String authenticate(String username, String password) {
        String filePath = "users.txt"; // Ensure this file exists in the correct location

        if (!Files.exists(Paths.get(filePath))) {
            JOptionPane.showMessageDialog(mainFrame, "File 'users.txt' not found. Please check the file location.", "File Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String storedUsername = parts[0].trim();
                    String storedPassword = parts[2].trim();
                    String role = parts[1].trim();
                    if (storedUsername.equals(username) && storedPassword.equals(password)) {
                        return role;
                    }
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(mainFrame, "Error reading user data from file.", "Error", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    private static void showMainMenu() {
        mainFrame.setTitle("Main Menu - Paws Shop System");
        mainFrame.setSize(400, 500);

        // Background Panel
        String backgroundImagePath = "R (2).jpeg"; // Update with correct path
        JPanel backgroundPanel = createBackgroundPanel(backgroundImagePath);

        // Button Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false); // Transparent panel
        buttonPanel.setLayout(new GridLayout(9, 1, 10, 10)); // Buttons with spacing
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); // Padding for spacing

        // Buttons for common functionalities
        JButton addPetSupplyButton = new JButton("Add Pet Supply");
        JButton viewSuppliesButton = new JButton("View Pet Supplies");
        JButton searchByCategoryButton = new JButton("Search Item by Category");
        JButton makeTransactionButton = new JButton("Make Transaction");
        JButton viewTransactionsButton = new JButton("View Transactions");
        JButton createCashierButton = new JButton("Create Cashier Account");
        JButton removeCashierButton = new JButton("Remove Cashier Account");
        JButton managePetSuppliesButton = new JButton("Manage Pet Supplies");
        JButton logoutButton = new JButton("Logout");

        // Add action listeners
        addPetSupplyButton.addActionListener(e -> PetSuppliesManager.addPetSupply(mainFrame));
        viewSuppliesButton.addActionListener(e -> PetSuppliesManager.viewPetSupplies(mainFrame));
        searchByCategoryButton.addActionListener(e -> PetSuppliesManager.searchByCategory(mainFrame));
        makeTransactionButton.addActionListener(e -> TransactionManager.makeTransaction(mainFrame));
        viewTransactionsButton.addActionListener(e -> TransactionManager.viewTransactions(mainFrame));
        createCashierButton.addActionListener(e -> AdminManager.createCashierAccount(mainFrame));
        removeCashierButton.addActionListener(e -> AdminManager.removeCashierAccount(mainFrame));
        managePetSuppliesButton.addActionListener(e -> PetSuppliesManager.managePetSupplies(mainFrame));
        logoutButton.addActionListener(e -> createLoginPage());

        // Display Manager-specific menu
        buttonPanel.removeAll(); // Remove all components before adding specific buttons
        if ("Manager".equalsIgnoreCase(currentRole)) {
            buttonPanel.add(addPetSupplyButton);
            buttonPanel.add(viewSuppliesButton);
            buttonPanel.add(searchByCategoryButton);
            buttonPanel.add(makeTransactionButton);
            buttonPanel.add(viewTransactionsButton);
            buttonPanel.add(createCashierButton);
            buttonPanel.add(removeCashierButton);
            buttonPanel.add(managePetSuppliesButton);
            buttonPanel.add(logoutButton);
        } else if ("Cashier".equalsIgnoreCase(currentRole)) {
            buttonPanel.setLayout(new GridLayout(6, 1, 10, 10)); // Adjust grid for fewer buttons
            buttonPanel.add(addPetSupplyButton);
            buttonPanel.add(viewSuppliesButton);
            buttonPanel.add(searchByCategoryButton);
            buttonPanel.add(makeTransactionButton);
            buttonPanel.add(viewTransactionsButton);
            buttonPanel.add(logoutButton);
        }

        // Combine background and button panel
        backgroundPanel.add(buttonPanel, BorderLayout.CENTER);

        mainFrame.setContentPane(backgroundPanel);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }
}
