package restaurant.util;

import restaurant.model.Order;

import java.io.*;
import java.util.ArrayList;
import java.util.List;


public class FileHandler {

    private static final String ORDERS_TEXT_FILE = "orders_log.txt";
    private static final String ORDERS_BINARY_FILE = "orders_data.ser";


    public static void saveOrderToTextFile(Order order) {
        try (FileWriter fw = new FileWriter(ORDERS_TEXT_FILE, true); // append mode
             BufferedWriter bw = new BufferedWriter(fw)) {

            bw.write(order.getBillSummary());
            bw.newLine();
            System.out.println("[FileHandler] Order saved to " + ORDERS_TEXT_FILE);

        } catch (IOException e) {
            System.out.println("[FileHandler] Error writing to file: " + e.getMessage());
        }
    }

 
    public static String loadOrdersFromTextFile() {
        StringBuilder content = new StringBuilder();
        File file = new File(ORDERS_TEXT_FILE);

        if (!file.exists()) {
            return "No previous orders found.";
        }

        try (FileReader fr = new FileReader(file);
             BufferedReader br = new BufferedReader(fr)) {

            String line;
            while ((line = br.readLine()) != null) {
                content.append(line).append("\n");
            }

        } catch (IOException e) {
            return "Error reading file: " + e.getMessage();
        }

        return content.length() > 0 ? content.toString() : "No previous orders found.";
    }

    // -------------------------------------------------------
    // BINARY FILE: Serialize list of Order objects to file
    // CONCEPT: Serialization (ObjectOutputStream)
    // -------------------------------------------------------
    public static void serializeOrders(List<Order> orders) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(ORDERS_BINARY_FILE))) {

            oos.writeObject(orders);
            System.out.println("[FileHandler] Orders serialized to " + ORDERS_BINARY_FILE);

        } catch (IOException e) {
            System.out.println("[FileHandler] Serialization error: " + e.getMessage());
        }
    }

    // -------------------------------------------------------
    // BINARY FILE: Deserialize Order objects from file
    // CONCEPT: Deserialization (ObjectInputStream)
    // -------------------------------------------------------
    @SuppressWarnings("unchecked")
    public static List<Order> deserializeOrders() {
        File file = new File(ORDERS_BINARY_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(file))) {

            List<Order> orders = (List<Order>) ois.readObject();
            System.out.println("[FileHandler] Orders deserialized from " + ORDERS_BINARY_FILE);
            return orders;

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[FileHandler] Deserialization error: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
