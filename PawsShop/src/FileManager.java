import javax.swing.table.DefaultTableModel;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    // Reads data from a file and returns it as a list of String arrays
    public static List<String[]> readDataFromFile(String filePath) {
        List<String[]> data = new ArrayList<>();
        File file = new File(filePath);

        // Ensure the file exists; create an empty file if it doesn't
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                System.err.println("Error creating file: " + e.getMessage());
            }
            return data; // Return empty data if file was just created
        }

        // Read data from the file
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] row = line.split(","); // Split by comma for CSV-like format
                data.add(row);
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }

        return data;
    }

    // Appends a single line of data to a file
    public static void appendDataToFile(String filePath, String dataLine) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath, true))) {
            bw.write(dataLine);
            bw.newLine(); // Add a new line after the data
        } catch (IOException e) {
            System.err.println("Error appending data to file: " + e.getMessage());
        }
    }

    // Overwrites the file with updated data
    public static void writeDataToFile(String filePath, List<String[]> data) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (String[] row : data) {
                bw.write(String.join(",", row)); // Join array elements with commas
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing data to file: " + e.getMessage());
        }
    }

    // Converts table data from DefaultTableModel to a list of String arrays
    public static List<String[]> tableModelToList(DefaultTableModel model) {
        List<String[]> data = new ArrayList<>();
        for (int row = 0; row < model.getRowCount(); row++) {
            String[] rowData = new String[model.getColumnCount()];
            for (int col = 0; col < model.getColumnCount(); col++) {
                rowData[col] = String.valueOf(model.getValueAt(row, col)); // Convert table cell value to String
            }
            data.add(rowData);
        }
        return data;
    }
}
