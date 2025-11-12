import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionManager {

    private static JLabel totalSumLabel;
    private static final String TRANSACTION_FILE = "transactions.txt";
    private static final String SUPPLIES_FILE = "pet_supplies.txt";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Transaction Manager");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(600, 400);
            frame.setLayout(new GridLayout(4, 1));

            totalSumLabel = new JLabel("Total: Rs. 0.00");
            frame.add(totalSumLabel);

            JButton makeTransactionButton = new JButton("Make Transaction");
            JButton viewTransactionsButton = new JButton("View Transactions");

            makeTransactionButton.addActionListener(e -> makeTransaction(frame));
            viewTransactionsButton.addActionListener(e -> viewTransactions(frame));

            JPanel buttonPanel = new JPanel();
            buttonPanel.add(makeTransactionButton);
            buttonPanel.add(viewTransactionsButton);
            frame.add(buttonPanel);

            frame.setVisible(true);
            updateTotalSum();
        });
    }

    public static void makeTransaction(JFrame mainFrame) {
        List<String[]> supplies = FileManager.readDataFromFile(SUPPLIES_FILE);

        if (supplies.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "No pet supplies found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<String[]> transactionItems = new ArrayList<>(); // To store multiple transactions

        // Table to display transaction items
        DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Category", "Item", "Price", "Quantity", "Total"}, 0);
        JTable transactionTable = new JTable(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(transactionTable);

        // Panel for transaction form
        JPanel transactionPanel = new JPanel(new BorderLayout());
        JPanel formPanel = new JPanel(new GridLayout(3, 2));
        JPanel buttonPanel = new JPanel();

        JComboBox<String> categoryComboBox = new JComboBox<>(supplies.stream().map(s -> s[1]).distinct().toArray(String[]::new));
        JComboBox<String> itemComboBox = new JComboBox<>();
        JTextField quantityField = new JTextField();

        // Populate items based on the selected category
        categoryComboBox.addActionListener(e -> {
            itemComboBox.removeAllItems();
            String selectedCategory = (String) categoryComboBox.getSelectedItem();
            supplies.stream()
                    .filter(s -> s[1].equals(selectedCategory))
                    .forEach(s -> itemComboBox.addItem(s[2]));
        });

        if (categoryComboBox.getItemCount() > 0) {
            categoryComboBox.setSelectedIndex(0);
            String selectedCategory = (String) categoryComboBox.getSelectedItem();
            supplies.stream()
                    .filter(s -> s[1].equals(selectedCategory))
                    .forEach(s -> itemComboBox.addItem(s[2]));
        }

        // Form fields
        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryComboBox);
        formPanel.add(new JLabel("Item:"));
        formPanel.add(itemComboBox);
        formPanel.add(new JLabel("Quantity:"));
        formPanel.add(quantityField);

        // Buttons for Add, Submit, and Bill
        JButton addButton = new JButton("Add product");
        JButton billButton = new JButton("Generate Bill ");
        JButton submitButton = new JButton("Save The Transaction ");


        buttonPanel.add(addButton);

        buttonPanel.add(billButton);
        buttonPanel.add(submitButton);

        transactionPanel.add(formPanel, BorderLayout.NORTH);
        transactionPanel.add(tableScrollPane, BorderLayout.CENTER);
        transactionPanel.add(buttonPanel, BorderLayout.SOUTH);

        JDialog transactionDialog = new JDialog(mainFrame, "Make Transaction", true);
        transactionDialog.setSize(600, 400);
        transactionDialog.setLocationRelativeTo(mainFrame);
        transactionDialog.setContentPane(transactionPanel);

        addButton.addActionListener(e -> {
            try {
                String selectedCategory = (String) categoryComboBox.getSelectedItem();
                String selectedItem = (String) itemComboBox.getSelectedItem();
                String quantityText = quantityField.getText().trim();

                if (selectedCategory == null || selectedItem == null || quantityText.isEmpty()) {
                    throw new IllegalArgumentException("Please ensure all fields are filled correctly.");
                }

                int quantity = Integer.parseInt(quantityText);
                if (quantity <= 0) {
                    throw new IllegalArgumentException("Quantity must be greater than zero.");
                }

                String[] selectedSupply = supplies.stream()
                        .filter(s -> s[1].equals(selectedCategory) && s[2].equals(selectedItem))
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("Selected item not found."));

                double price = Double.parseDouble(selectedSupply[3]);
                double total = price * quantity;

                // Add the item to the transaction list and table
                String[] transaction = {selectedCategory, selectedItem, String.format("%.2f", price), String.valueOf(quantity), String.format("%.2f", total)};
                transactionItems.add(transaction);
                tableModel.addRow(transaction);

                quantityField.setText(""); // Clear quantity field for next entry
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(transactionDialog, "Quantity must be a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(transactionDialog, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        billButton.addActionListener(e -> {
            if (transactionItems.isEmpty()) {
                JOptionPane.showMessageDialog(transactionDialog, "No items added to the transaction.", "Bill", JOptionPane.INFORMATION_MESSAGE);
            } else {
                StringBuilder summary = new StringBuilder("Transaction Summary:\n");
                double grandTotal = 0;
                for (String[] item : transactionItems) {
                    summary.append(String.format("Category: %s, Item: %s, Price: Rs. %.2f, Quantity: %s, Total: Rs. %.2f\n",
                            item[0], item[1], Double.parseDouble(item[2]), item[3], Double.parseDouble(item[4])));
                    grandTotal += Double.parseDouble(item[4]);
                }
                summary.append(String.format("Grand Total: Rs. %.2f", grandTotal));
                JOptionPane.showMessageDialog(transactionDialog, summary.toString(), "Bill", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        submitButton.addActionListener(e -> {
            if (!transactionItems.isEmpty()) {
                for (String[] transaction : transactionItems) {
                    FileManager.appendDataToFile(TRANSACTION_FILE, String.join(",", transaction));
                }
                JOptionPane.showMessageDialog(transactionDialog, "Transactions successfully saved.", "Submit", JOptionPane.INFORMATION_MESSAGE);
                updateTotalSum();
                transactionDialog.dispose(); // Close the dialog
            } else {
                JOptionPane.showMessageDialog(transactionDialog, "No transactions to submit.", "Submit", JOptionPane.WARNING_MESSAGE);
            }
        });

        transactionDialog.setVisible(true);
    }

    public static void viewTransactions(JFrame parentFrame) {
        JFrame viewFrame = new JFrame("View Transactions");
        viewFrame.setSize(600, 400);
        viewFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        DefaultTableModel model = new DefaultTableModel(new String[]{"Category", "Item", "Price", "Quantity", "Total"}, 0);
        JTable transactionTable = new JTable(model);

        // Load data from the file
        List<String[]> transactions = FileManager.readDataFromFile(TRANSACTION_FILE);
        for (String[] row : transactions) {
            if (row.length == 5) { // Ensure valid row format
                model.addRow(row);
            }
        }

        JScrollPane scrollPane = new JScrollPane(transactionTable);
        viewFrame.add(scrollPane, BorderLayout.CENTER);

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> {
            int selectedRow = transactionTable.getSelectedRow();
            if (selectedRow != -1) {
                model.removeRow(selectedRow); // Remove row from table model
                List<String[]> updatedData = FileManager.tableModelToList(model);
                FileManager.writeDataToFile(TRANSACTION_FILE, updatedData); // Save updated file
                updateTotalSum();
            }
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(deleteButton);
        viewFrame.add(buttonPanel, BorderLayout.SOUTH);

        viewFrame.setLocationRelativeTo(parentFrame);
        viewFrame.setVisible(true);
    }

    private static void updateTotalSum() {
        if (totalSumLabel == null) return;

        double totalSum = FileManager.readDataFromFile(TRANSACTION_FILE).stream()
                .mapToDouble(row -> Double.parseDouble(row[4]))
                .sum();
        totalSumLabel.setText("Total: Rs. " + String.format("%.2f", totalSum));
    }
}
