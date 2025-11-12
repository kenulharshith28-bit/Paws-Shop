import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PetSuppliesManager {

    public static void viewPetSupplies(JFrame mainFrame) {
        String[] columnNames = {"ID", "Category", "Item Name", "Price (Rs.)"};
        List<String[]> data = FileManager.readDataFromFile("pet_supplies.txt");

        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "No pet supplies found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        DefaultTableModel tableModel = new DefaultTableModel(data.toArray(new String[0][0]), columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(mainFrame, mainPanel, "Pet Supplies", JOptionPane.PLAIN_MESSAGE);
    }

    public static void managePetSupplies(JFrame mainFrame) {
        String[] columnNames = {"ID", "Category", "Item Name", "Price (Rs.)"};
        List<String[]> data = FileManager.readDataFromFile("pet_supplies.txt");

        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "No pet supplies found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        DefaultTableModel tableModel = new DefaultTableModel(data.toArray(new String[0][0]), columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make all cells non-editable
            }
        };

        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        JButton deleteButton = new JButton("Delete Selected");

        // Add functionality to delete pet supplies
        deleteButton.addActionListener(e -> deletePetSupply(table, tableModel, mainFrame));

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(deleteButton);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(mainFrame, mainPanel, "Manage Pet Supplies", JOptionPane.PLAIN_MESSAGE);
    }



    public static void searchByCategory(JFrame mainFrame) {
        // Prompt the user to enter a category
        String category = JOptionPane.showInputDialog(mainFrame, "Enter Category to Search:", "Search by Category", JOptionPane.PLAIN_MESSAGE);

        // If the user cancels or enters an empty category, return early
        if (category == null || category.trim().isEmpty()) {
            return;
        }

        // Fetch the pet supplies data
        List<String[]> data = FileManager.readDataFromFile("pet_supplies.txt");
        List<String[]> filteredData = new ArrayList<>();

        // Filter pet supplies by the entered category
        for (String[] row : data) {
            if (row[1].equalsIgnoreCase(category.trim())) {
                filteredData.add(row);
            }
        }

        // If no data is found for the category, show a message and return
        if (filteredData.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "No pet supplies found for the category: " + category, "No Results", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Create a table to display the filtered data
        String[] columnNames = {"ID", "Category", "Item Name", "Price (Rs.)"};
        DefaultTableModel tableModel = new DefaultTableModel(filteredData.toArray(new String[0][0]), columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make the table cells non-editable
            }
        };

        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Show the results in a message dialog
        JOptionPane.showMessageDialog(mainFrame, mainPanel, "Search Results - " + category, JOptionPane.PLAIN_MESSAGE);
    }

    private static void deletePetSupply(JTable table, DefaultTableModel tableModel, JFrame mainFrame) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Please select a row to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int deleteConfirm = JOptionPane.showConfirmDialog(mainFrame, "Are you sure you want to delete this item?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (deleteConfirm == JOptionPane.YES_OPTION) {
            tableModel.removeRow(selectedRow);

            List<String[]> updatedData = FileManager.tableModelToList(tableModel);
            FileManager.writeDataToFile("pet_supplies.txt", updatedData);

            JOptionPane.showMessageDialog(mainFrame, "Pet supply deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public static void addPetSupply(JFrame mainFrame) {
        JTextField categoryField = new JTextField();
        JTextField itemField = new JTextField();
        JTextField priceField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.add(new JLabel("Category:"));
        panel.add(categoryField);
        panel.add(new JLabel("Item:"));
        panel.add(itemField);
        panel.add(new JLabel("Price (Rs.):"));
        panel.add(priceField);

        int result = JOptionPane.showConfirmDialog(mainFrame, panel, "Add Pet Supply", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String category = categoryField.getText().trim();
            String item = itemField.getText().trim();
            String priceText = priceField.getText().trim();

            try {
                double price = Double.parseDouble(priceText);
                List<String[]> supplies = FileManager.readDataFromFile("pet_supplies.txt");
                int nextId = supplies.size() + 1;
                String newSupply = nextId + "," + category + "," + item + "," + price + "0";

                FileManager.appendDataToFile("pet_supplies.txt", newSupply);
                JOptionPane.showMessageDialog(mainFrame, "Pet supply added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(mainFrame, "Price must be a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

    }
}
